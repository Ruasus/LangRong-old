package me.ruasus.lrcore.common.managers;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import org.mariadb.jdbc.Driver;

public class CoreRDBMS {
  public record Config(
    String host,
    int port,
    String sslMode,
    String database,
    String username,
    String password,
    int maxPoolSize,
    int minIdle,
    long connectionTimeout,
    long idleTimeout,
    long maxLifetime
  ) {}

  private static final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
  private static volatile HikariDataSource hds;
  private static volatile Config current;

  static {
    try {
      DriverManager.registerDriver(new Driver());
    } catch (SQLException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  @FunctionalInterface
  public interface ResultMapper<T> {
    T map(ResultSet rs) throws SQLException;
  }

  private static String quote(String str) {
    return "`" + str.replace("`", "``") + "`";
  }

  public static Connection connection() throws SQLException {
    HikariDataSource source = hds;
    if (source == null)
      throw new SQLException("CoreRDBMS not initialized.");
    return source.getConnection();
  }

  public static void close() {
    HikariDataSource source = hds;
    if (source != null)
      source.close();
    current = null;
  }

  public static void reload(final Config cfg) {
    if (cfg.equals(current))
      return;
    String url = "jdbc:mariadb://" + cfg.host() + ":" + cfg.port() + "/";
    String ssl = "?sslMode=" + cfg.sslMode();
    try (
      Connection c = DriverManager.getConnection(url + ssl, cfg.username(), cfg.password());
      Statement s = c.createStatement()
    ) {
      s.execute("CREATE DATABASE IF NOT EXISTS " + quote(cfg.database()) + " CHARACTER SET utf8mb4 COLLATE utf8mb4_bin");
    } catch (SQLException e) {
      throw new RuntimeException("Failed to create database: " + e.getMessage(), e);
    }
    HikariConfig config = new HikariConfig();
    config.setJdbcUrl(url + cfg.database() + ssl);
    config.setUsername(cfg.username());
    config.setPassword(cfg.password());
    config.setMaximumPoolSize(cfg.maxPoolSize());
    config.setMinimumIdle(cfg.minIdle());
    config.setConnectionTimeout(cfg.connectionTimeout());
    config.setIdleTimeout(cfg.idleTimeout());
    config.setMaxLifetime(cfg.maxLifetime());
    HikariDataSource next = new HikariDataSource(config);
    lock.writeLock().lock();
    try {
      HikariDataSource old = hds;
      hds = next;
      current = cfg;
      if (old != null)
        old.close();
    } finally {
      lock.writeLock().unlock();
    }
  }

  private static void params(final PreparedStatement ps, final Object... params) throws SQLException {
    if (params == null)
      throw new IllegalArgumentException("Params must not be null.");
    int idx = 1;
    for (Object p : params) {
      switch (p) {
        case null -> ps.setNull(idx++, Types.NULL);
        case Boolean b -> ps.setBoolean(idx++, b);
        case Long l -> ps.setLong(idx++, l);
        case Integer n -> ps.setInt(idx++, n);
        case String s -> ps.setString(idx++, s);
        case UUID uuid -> {
          ps.setLong(idx++, uuid.getMostSignificantBits());
          ps.setLong(idx++, uuid.getLeastSignificantBits());
        } default -> throw new IllegalArgumentException("Invalid type: " + p.getClass());
      }
    }
  }

  public static void table(final String name, final Map<String, String> columns, final Set<String> primaryKeys) {
    try (
      Connection c = connection();
      Statement s = c.createStatement()
    ) {
      DatabaseMetaData meta = c.getMetaData();
      String catalog = c.getCatalog();
      String esc = meta.getSearchStringEscape();
      String pattern = name.replace(esc, esc + esc).replace("_", esc + "_").replace("%", esc + "%");
      String quotedName = quote(name);
      String keys = primaryKeys.stream().map(CoreRDBMS::quote).collect(Collectors.joining(", "));
      boolean exists;
      try (ResultSet rs = meta.getTables(catalog, null, pattern, null)) {
        exists = rs.next();
      }
      if (!exists) {
        StringBuilder sb = new StringBuilder("CREATE TABLE IF NOT EXISTS ").append(quotedName).append(" (");
        for (var col : columns.entrySet())
          sb.append(quote(col.getKey())).append(" ").append(col.getValue()).append(", ");
        if (!primaryKeys.isEmpty())
          sb.append("PRIMARY KEY (").append(keys).append(")");
        else
          sb.setLength(sb.length() - 2);
        sb.append(") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin");
        s.execute(sb.toString());
        return;
      }
      Set<String> existing = new HashSet<>();
      try (ResultSet rs = meta.getColumns(catalog, null, pattern, null)) {
        while (rs.next())
          existing.add(rs.getString("COLUMN_NAME"));
      }
      for (var col : columns.entrySet())
        if (!existing.contains(col.getKey()))
          s.execute("ALTER TABLE " + quotedName + " ADD COLUMN IF NOT EXISTS " + quote(col.getKey()) + " " + col.getValue());
      if (!primaryKeys.isEmpty()) {
        Set<String> existingPKs = new HashSet<>();
        try (ResultSet rs = meta.getPrimaryKeys(catalog, null, name)) {
          while (rs.next())
            existingPKs.add(rs.getString("COLUMN_NAME"));
        }
        if (!existingPKs.equals(primaryKeys))
          s.execute("ALTER TABLE " + quotedName + (existingPKs.isEmpty() ? "" : " DROP PRIMARY KEY,") + " ADD PRIMARY KEY (" + keys + ")");
      }
    } catch (SQLException e) {
      throw new RuntimeException("Table update failed: " + e.getMessage(), e);
    }
  }

  public static int update(final String query, final Object... params) {
    lock.readLock().lock();
    try (
      Connection c = CoreRDBMS.connection();
      PreparedStatement ps = c.prepareStatement(query)
    ) {
      params(ps, params);
      return ps.executeUpdate();
    } catch (SQLException e) {
      throw new RuntimeException("Update failed: " + e.getMessage(), e);
    } finally {
      lock.readLock().unlock();
    }
  }

  public static <T> T query(final String query, final ResultMapper<T> mapper, final Object... params) {
    lock.readLock().lock();
    try (
      Connection c = CoreRDBMS.connection();
      PreparedStatement ps = c.prepareStatement(query)
    ) {
      params(ps, params);
      try (ResultSet rs = ps.executeQuery()) {
        return mapper.map(rs);
      }
    } catch (SQLException e) {
      throw new RuntimeException("Query failed: " + e.getMessage(), e);
    } finally {
      lock.readLock().unlock();
    }
  }

  public static void CreateMessages(boolean enabled) {
    if (!enabled)
      return;
    Map<String, String> cols = new LinkedHashMap<>();
    cols.put("id", "BIGINT AUTO_INCREMENT");
    cols.put("channel", "VARCHAR(64) NOT NULL");
    cols.put("sender", "VARCHAR(36) NOT NULL");
    cols.put("data", "LONGTEXT NOT NULL");
    cols.put("created_at", "TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP");
    table("lr_messages", cols, Set.of("id"));
  }

  public static void CreateServers() {
    Map<String, String> cols = new LinkedHashMap<>();
    cols.put("id", "VARCHAR(255) NOT NULL");
    cols.put("display", "TEXT");
    cols.put("max_players", "INT NOT NULL DEFAULT 0");
    table("lr_servers", cols, Set.of("id"));
  }

  public static boolean createServer(String id) {
    return update("INSERT IGNORE INTO `lr_servers` (`id`) VALUES (?)", id) > 0;
  }

  public static boolean deleteServer(String id) {
    return CoreRDBMS.update("DELETE FROM `lr_servers` WHERE `id` = ?", id) > 0;
  }
}
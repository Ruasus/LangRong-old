package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.stream.Collectors;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public final class SQL {
  private static final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
  private static volatile HikariDataSource hds;
  private static volatile Config current;
  private static volatile Class<? extends Dialect> currentDialect;

  private SQL() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void reload(final Dialect dialect, final Config config) {
    if (config.equals(current) && dialect.getClass() == currentDialect)
      return;
    String url = dialect.url(config.host(), config.port(), config.sslLevel());
    int split = url.indexOf('?');
    String base = split < 0 ? url : url.substring(0, split);
    String query = split < 0 ? "" : url.substring(split);
    try (
      Connection c = DriverManager.getConnection(base + query, config.username(), config.password());
      Statement s = c.createStatement()
    ) {
      boolean exists;
      try (ResultSet rs = c.getMetaData().getCatalogs()) {
        exists = false;
        while (rs.next())
          if (rs.getString("TABLE_CAT").equals(config.database())) {
            exists = true;
            break;
          }
      }
      if (!exists)
        s.execute(dialect.createDatabase(config.database()));
    } catch (SQLException e) {
      throw new RuntimeException("Failed to create database: " + e.getMessage(), e);
    }
    HikariConfig hc = new HikariConfig();
    hc.setJdbcUrl(base + config.database() + query);
    hc.setUsername(config.username());
    hc.setPassword(config.password());
    hc.setMaximumPoolSize(config.maxPoolSize());
    hc.setMinimumIdle(config.minIdle());
    hc.setConnectionTimeout(config.connectionTimeout());
    hc.setIdleTimeout(config.idleTimeout());
    hc.setMaxLifetime(config.maxLifetime());
    HikariDataSource next = new HikariDataSource(hc);
    lock.writeLock().lock();
    try {
      HikariDataSource old = hds;
      hds = next;
      current = config;
      currentDialect = dialect.getClass();
      if (old != null)
        old.close();
    } finally {
      lock.writeLock().unlock();
    }
  }

  public static Connection connection() throws SQLException {
    HikariDataSource source = hds;
    if (source == null)
      throw new SQLException("RDBMS not initialized.");
    return source.getConnection();
  }

  public static void close() {
    lock.writeLock().lock();
    try {
      HikariDataSource source = hds;
      hds = null;
      current = null;
      currentDialect = null;
      if (source != null)
        source.close();
    } finally {
      lock.writeLock().unlock();
    }
  }

  public static void table(final Dialect dialect, final String name, final Map<String, String> columns, final Set<String> primaryKeys) {
    try (
      Connection c = connection();
      Statement s = c.createStatement()
    ) {
      DatabaseMetaData meta = c.getMetaData();
      String catalog = c.getCatalog();
      String esc = meta.getSearchStringEscape();
      String pattern = name.replace(esc, esc + esc).replace("_", esc + "_").replace("%", esc + "%");
      String quotedName = dialect.quote(name);
      String keys = primaryKeys.stream().map(dialect::quote).collect(Collectors.joining(", "));
      boolean exists;
      try (ResultSet rs = meta.getTables(catalog, null, pattern, null)) {
        exists = rs.next();
      }
      if (!exists) {
        StringBuilder sb = new StringBuilder("CREATE TABLE IF NOT EXISTS ").append(quotedName).append(" (");
        for (var col : columns.entrySet())
          sb.append(dialect.quote(col.getKey())).append(" ").append(col.getValue()).append(", ");
        if (!primaryKeys.isEmpty())
          sb.append("PRIMARY KEY (").append(keys).append(")");
        else
          sb.setLength(sb.length() - 2);
        sb.append(") ").append(dialect.tableOptions());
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
          s.execute("ALTER TABLE " + quotedName + " ADD COLUMN " + dialect.quote(col.getKey()) + " " + col.getValue());
      if (!primaryKeys.isEmpty()) {
        Set<String> existingPKs = new HashSet<>();
        try (ResultSet rs = meta.getPrimaryKeys(catalog, null, name)) {
          while (rs.next())
            existingPKs.add(rs.getString("COLUMN_NAME"));
        }
        if (!existingPKs.equals(primaryKeys))
          s.execute("ALTER TABLE " + quotedName + (existingPKs.isEmpty() ? "" : " " + dialect.dropPrimaryKey(name) + ",") + " ADD PRIMARY KEY (" + keys + ")");
      }
    } catch (SQLException e) {
      throw new RuntimeException("Table update failed: " + e.getMessage(), e);
    }
  }

  public static <T> T query(final String query, final ResultMapper<T> mapper, final Object... params) {
    lock.readLock().lock();
    try (
      Connection c = connection();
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

  public static int update(final String query, final Object... params) {
    lock.readLock().lock();
    try (
      Connection c = connection();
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

  @FunctionalInterface
  public interface ResultMapper<T> {
    T map(ResultSet rs) throws SQLException;
  }

  public record Config(String host, int port, int sslLevel, String database, String username, String password, int maxPoolSize, int minIdle, long connectionTimeout, long idleTimeout, long maxLifetime) {}
}
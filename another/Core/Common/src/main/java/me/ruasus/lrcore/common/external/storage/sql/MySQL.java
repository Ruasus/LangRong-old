package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.stream.Collectors;

import com.mysql.cj.jdbc.Driver;

public final class MySQL implements Dialect {
  static {
    try {
      DriverManager.registerDriver(new Driver());
    } catch (SQLException e) {
      throw new ExceptionInInitializerError(e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String autoIncrement() {
    return "BIGINT AUTO_INCREMENT";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String createDatabase(final String name) {
    return "CREATE DATABASE IF NOT EXISTS " + quote(name) + " CHARACTER SET utf8mb4 COLLATE utf8mb4_bin";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String dropPrimaryKey(final String table) {
    return "DROP PRIMARY KEY";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String insertIgnore(final String table, final String... columns) {
    return "INSERT IGNORE INTO " + quote(table) + " (" + Arrays.stream(columns).map(this::quote).collect(Collectors.joining(", ")) + ") VALUES (" + "?, ".repeat(columns.length - 1) + "?)";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String quote(final String identifier) {
    return "`" + identifier.replace("`", "``") + "`";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String sslMode(final int sslLevel) {
    return switch (sslLevel) {
      case 1 -> "disabled";
      case 2 -> "preferred";
      case 3 -> "required";
      case 4 -> "verify_ca";
      case 5 -> "verify_identity";
      default -> throw new IllegalArgumentException("Unsupported ssl_level for MySQL: " + sslLevel);
    };
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String tableOptions() {
    return "ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String url(final String host, final int port, final int sslLevel) {
    return "jdbc:mysql://" + host + ":" + port + "/?sslMode=" + sslMode(sslLevel);
  }
}
package me.ruasus.lrcore.common.external.storage.sql;

import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.postgresql.Driver;

public final class PostgreSQL implements Dialect {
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
    return "BIGSERIAL";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String createDatabase(final String name) {
    return "CREATE DATABASE " + quote(name) + " ENCODING 'UTF8'";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String dropPrimaryKey(final String table) {
    return "DROP CONSTRAINT " + quote(table + "_pkey");
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String insertIgnore(final String table, final String... columns) {
    return "INSERT INTO " + quote(table) + " (" + Arrays.stream(columns).map(this::quote).collect(Collectors.joining(", ")) + ") VALUES (" + "?, ".repeat(columns.length - 1) + "?) ON CONFLICT DO NOTHING";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String quote(final String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String sslMode(final int sslLevel) {
    return switch (sslLevel) {
      case 1 -> "disable";
      case 2 -> "prefer";
      case 3 -> "require";
      case 4 -> "verify-ca";
      case 5 -> "verify-full";
      default -> throw new IllegalArgumentException("Unsupported ssl_level for PostgreSQL: " + sslLevel);
    };
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String tableOptions() {
    return "";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String url(final String host, final int port, final int sslLevel) {
    return "jdbc:postgresql://" + host + ":" + port + "/?sslmode=" + sslMode(sslLevel);
  }
}
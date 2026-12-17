package me.ruasus.lrcore.common.external.storage.sql;

public interface Dialect {
  
  String autoIncrement();
  
  String createDatabase(final String name);

  String dropPrimaryKey(final String table);

  String insertIgnore(final String table, final String... columns);
  
  String quote(final String identifier);

  String sslMode(final int sslLevel);

  String tableOptions();

  String url(final String host, final int port, final int sslLevel);
}
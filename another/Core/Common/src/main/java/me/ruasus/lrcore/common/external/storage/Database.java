package me.ruasus.lrcore.common.external.storage;

import me.ruasus.lrcore.common.external.storage.sql.Dialect;
import me.ruasus.lrcore.common.external.storage.sql.MariaDB;
import me.ruasus.lrcore.common.external.storage.sql.MySQL;
import me.ruasus.lrcore.common.external.storage.sql.PostgreSQL;
import me.ruasus.lrcore.common.external.storage.sql.SQL;

public final class Database {
  private static volatile Dialect dialect;

  private Database() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void reload(final Type type, final SQL.Config config) {
    Dialect next = switch (type) {
      case MARIADB -> new MariaDB();
      case MYSQL -> new MySQL();
      case POSTGRESQL -> new PostgreSQL();
    };
    SQL.reload(next, config);
    dialect = next;
  }

  public static Dialect dialect() {
    return dialect;
  }

  public enum Type {
    MARIADB,
    MYSQL,
    POSTGRESQL
  }
}
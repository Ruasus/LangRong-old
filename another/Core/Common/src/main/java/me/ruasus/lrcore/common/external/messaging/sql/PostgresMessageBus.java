package me.ruasus.lrcore.common.external.messaging.sql;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;

import org.postgresql.PGConnection;
import org.postgresql.PGNotification;

import me.ruasus.lrcore.common.external.messaging.MessageBus;
import me.ruasus.lrcore.common.external.storage.sql.PostgreSQL;
import me.ruasus.lrcore.common.external.storage.sql.SQL;

public final class PostgresMessageBus implements MessageBus {
  private static final System.Logger logger = System.getLogger(PostgresMessageBus.class.getName());
  private final Connection connection;
  private final Map<String, List<Consumer<String>>> handlers = new ConcurrentHashMap<>();
  private final Thread thread;

  public PostgresMessageBus(final SQL.Config config) {
    String url = "jdbc:postgresql://" + config.host() + ":" + config.port() + "/" + config.database() + "?sslmode=" + new PostgreSQL().sslMode(config.sslLevel());
    try {
      this.connection = DriverManager.getConnection(url, config.username(), config.password());
    } catch (SQLException e) {
      throw new RuntimeException("Failed to open listen connection: " + e.getMessage(), e);
    }
    this.thread = new Thread(this::loop, "lr-postgres-listener");
    thread.setDaemon(true);
    thread.start();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public synchronized void subscribe(final String channel, final Consumer<String> handler) {
    boolean first = !handlers.containsKey(channel);
    handlers.computeIfAbsent(channel, k -> new CopyOnWriteArrayList<>()).add(handler);
    if (first)
      listen(channel);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void publish(final String channel, final String payload) {
    SQL.update("NOTIFY " + quote(channel) + ", '" + payload.replace("'", "''") + "'");
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void close() {
    thread.interrupt();
    try {
      connection.close();
    } catch (SQLException e) {}
  }

  private void listen(final String channel) {
    try (Statement s = connection.createStatement()) {
      s.execute("LISTEN " + quote(channel));
    } catch (SQLException e) {
      throw new RuntimeException("Listen failed: " + e.getMessage(), e);
    }
  }

  private void loop() {
    try {
      PGConnection pg = connection.unwrap(PGConnection.class);
      while (!Thread.currentThread().isInterrupted()) {
        PGNotification[] notifications = pg.getNotifications(0);
        if (notifications == null)
          continue;
        for (PGNotification n : notifications) {
          List<Consumer<String>> list = handlers.get(n.getName());
          if (list == null)
            continue;
          for (Consumer<String> handler : list) {
            try {
              handler.accept(n.getParameter());
            } catch (RuntimeException e) {
              logger.log(System.Logger.Level.ERROR, "Handler failed on channel: " + n.getName(), e);
            }
          }
        }
      }
    } catch (SQLException e) {}
  }

  private static String quote(final String identifier) {
    return "\"" + identifier.replace("\"", "\"\"") + "\"";
  }
}
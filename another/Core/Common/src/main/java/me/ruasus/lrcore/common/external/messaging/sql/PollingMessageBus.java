package me.ruasus.lrcore.common.external.messaging.sql;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

import me.ruasus.lrcore.common.external.messaging.MessageBus;
import me.ruasus.lrcore.common.external.storage.Database;
import me.ruasus.lrcore.common.external.storage.sql.SQL;

public final class PollingMessageBus implements MessageBus {
  private final Config config;
  private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
  private final Map<String, List<Consumer<String>>> handlers = new ConcurrentHashMap<>();
  private final String sender = UUID.randomUUID().toString();
  private volatile long lastId;

  public PollingMessageBus(final Config config) {
    this.config = config;
    init();
    this.lastId = SQL.query("SELECT MAX(id) FROM lr_messages", rs -> rs.next() ? rs.getLong(1) : 0L);
    schedule(this::poll, config.pollingInterval());
    schedule(this::clean, config.cleaningInterval());
  }

  private void init() {
    Map<String, String> columns = new LinkedHashMap<>();
    columns.put("id", Database.dialect().autoIncrement());
    columns.put("channel", "VARCHAR(64) NOT NULL");
    columns.put("sender", "VARCHAR(36) NOT NULL");
    columns.put("data", "TEXT NOT NULL");
    columns.put("created_at", "BIGINT NOT NULL");
    SQL.table(Database.dialect(), "lr_messages", columns, Set.of("id"));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void subscribe(final String channel, final Consumer<String> handler) {
    handlers.computeIfAbsent(channel, k -> new CopyOnWriteArrayList<>()).add(handler);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void publish(final String channel, final String payload) {
    SQL.update("INSERT INTO lr_messages (channel, data, sender, created_at) VALUES (?, ?, ?, ?)", channel, payload, sender, System.currentTimeMillis());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void close() {
    executor.shutdown();
  }

  private void schedule(final Runnable task, final int interval) {
    executor.scheduleWithFixedDelay(() -> {
      try {
        task.run();
      } catch (RuntimeException e) {
        e.printStackTrace();
      }
    }, interval, interval, TimeUnit.SECONDS);
  }

  private void poll() {
    SQL.query(
      "SELECT id, channel, data FROM lr_messages WHERE id > ? AND sender != ? ORDER BY id",
      rs -> {
        List<Object[]> rows = new ArrayList<>();
        while (rs.next())
          rows.add(new Object[] { rs.getLong("id"), rs.getString("channel"), rs.getString("data") });
        return rows;
      },
      lastId,
      sender
    ).forEach(row -> {
      lastId = (long) row[0];
      List<Consumer<String>> list = handlers.get((String) row[1]);
      if (list != null)
        list.forEach(h -> h.accept((String) row[2]));
    });
  }

  private void clean() {
    SQL.update("DELETE FROM lr_messages WHERE created_at < ?", System.currentTimeMillis() - config.cleaningInterval() * 2000L);
  }

  public record Config(int pollingInterval, int cleaningInterval) {}
}
package me.ruasus.lrcore.common.managers;

import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.BiConsumer;

public final class CoreMessenger {
  public record Config(
    boolean enable,
    int pollingInterval,
    int cleaningInterval
  ) {}

  private record Message(long id, String channel, String data) {}

  private static final String sender = UUID.randomUUID().toString();
  private static ScheduledExecutorService executor;
  private static Config current;
  private static long lastId = -1;

  private CoreMessenger() {}

  public static synchronized void reload(final Config cfg, final BiConsumer<String, String> consumer) {
    if (cfg.equals(current))
      return;
    if (!cfg.enable()) {
      close();
      current = cfg;
      return;
    }
    if (lastId < 0)
      lastId = CoreRDBMS.query("SELECT MAX(`id`) FROM `lr_messages`", rs -> rs.next() ? rs.getLong(1) : 0L);
    shutdown();
    current = cfg;
    executor = Executors.newSingleThreadScheduledExecutor();
    schedule(() -> poll(consumer), cfg.pollingInterval());
    schedule(CoreMessenger::clean, cfg.cleaningInterval());
  }

  public static synchronized void send(final String channel, final Object... args) {
    if (lastId < 0)
      return;
    CoreRDBMS.update(
      "INSERT INTO `lr_messages` (`channel`, `data`, `sender`) VALUES (?, ?, ?)",
      channel,
      Base64.getEncoder().encodeToString(CoreBAOS.from(args)),
      sender
    );
  }

  public static synchronized void close() {
    shutdown();
    current = null;
    lastId = -1;
  }

  private static void schedule(final Runnable task, final int interval) {
    executor.scheduleWithFixedDelay(
      () -> {
        try {
          task.run();
        } catch (RuntimeException e) {
          e.printStackTrace();
        }
      },
      interval,
      interval,
      TimeUnit.SECONDS
    );
  }

  private static synchronized void poll(final BiConsumer<String, String> consumer) {
    if (lastId < 0)
      return;
    CoreRDBMS.query(
      "SELECT `id`, `channel`, `data` FROM `lr_messages` WHERE `id` > ? AND `sender` != ? AND `created_at` > (NOW() - INTERVAL ? SECOND) ORDER BY `id`",
      rs -> {
        List<Message> messages = new ArrayList<>();
        while (rs.next())
          messages.add(new Message(rs.getLong("id"), rs.getString("channel"), rs.getString("data")));
        return messages;
      },
      lastId,
      sender,
      current.cleaningInterval()
    ).forEach(message -> {
      lastId = message.id();
      consumer.accept(message.channel(), message.data());
    });
  }

  private static synchronized void clean() {
    if (lastId < 0)
      return;
    CoreRDBMS.update(
      "DELETE FROM `lr_messages` WHERE `created_at` < (NOW() - INTERVAL ? SECOND)",
      current.cleaningInterval() * 2
    );
  }

  private static void shutdown() {
    if (executor == null)
      return;
    executor.shutdown();
    executor = null;
  }
}
package me.ruasus.lrcore.common.external.messaging.redis;

import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.CountDownLatch;
import java.util.function.Consumer;

import me.ruasus.lrcore.common.external.messaging.MessageBus;
import redis.clients.jedis.Connection;
import redis.clients.jedis.JedisPubSub;

public final class RedisMessageBus implements MessageBus {
  private static final System.Logger logger = System.getLogger(RedisMessageBus.class.getName());
  private final Map<String, List<Consumer<String>>> handlers = new ConcurrentHashMap<>();
  private final String sender = UUID.randomUUID().toString();
  private volatile JedisPubSub pubSub;
  private volatile CountDownLatch ready;
  private volatile Thread thread;

  /**
   * {@inheritDoc}
   */
  @Override
  public synchronized void subscribe(final String channel, final Consumer<String> handler) {
    handlers.computeIfAbsent(channel, k -> new CopyOnWriteArrayList<>()).add(handler);
    if (thread == null)
      start(channel);
    else {
      await();
      pubSub.subscribe(channel);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void publish(final String channel, final String payload) {
    Redis.connection().publish(channel, sender + payload);
  }

  public synchronized void reconnect() {
    if (thread == null)
      return;
    String[] channels = handlers.keySet().toArray(new String[0]);
    stop();
    start(channels);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void close() {
    stop();
  }

  private void start(final String... channels) {
    CountDownLatch latch = new CountDownLatch(1);
    JedisPubSub listener = new JedisPubSub() {
      @Override
      public void onMessage(final String channel, final String message) {
        if (message.startsWith(sender))
          return;
        List<Consumer<String>> list = handlers.get(channel);
        if (list == null)
          return;
        String payload = message.substring(sender.length());
        for (Consumer<String> handler : list) {
          try {
            handler.accept(payload);
          } catch (RuntimeException e) {
            logger.log(System.Logger.Level.ERROR, "Handler failed on channel: " + channel, e);
          }
        }
      }

      @Override
      public void onSubscribe(final String channel, final int subscribedChannels) {
        latch.countDown();
      }
    };

    Thread worker = new Thread(() -> {
      try (Connection connection = Redis.connection().getPool().getResource()) {
        listener.proceed(connection, channels);
      } catch (RuntimeException e) {
        if (thread == Thread.currentThread())
          logger.log(System.Logger.Level.ERROR, "Redis subscriber stopped.", e);
      } finally {
        latch.countDown();
      }
    }, "lr-redis-subscriber");

    worker.setDaemon(true);
    ready = latch;
    pubSub = listener;
    thread = worker;
    worker.start();
  }

  private void await() {
    try {
      if (!ready.await(10, java.util.concurrent.TimeUnit.SECONDS))
        throw new IllegalStateException("Redis subscriber initialization timed out.");
      if (thread == null || !thread.isAlive() || !pubSub.isSubscribed())
        throw new IllegalStateException("Redis subscriber is not running.");
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      throw new IllegalStateException("Interrupted while waiting for Redis subscriber.", e);
    }
  }

  private void stop() {
    JedisPubSub listener = pubSub;
    Thread worker = thread;
    pubSub = null;
    thread = null;
    if (listener != null && listener.isSubscribed()) {
      try {
        listener.unsubscribe();
      } catch (RuntimeException e) {}
    }
    if (worker != null)
      worker.interrupt();
  }
}
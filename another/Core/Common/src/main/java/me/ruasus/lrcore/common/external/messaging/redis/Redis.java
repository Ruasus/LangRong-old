package me.ruasus.lrcore.common.external.messaging.redis;

import redis.clients.jedis.DefaultJedisClientConfig;
import redis.clients.jedis.RedisClient;

public final class Redis {
  private static volatile RedisClient client;
  private static volatile Config current;

  private Redis() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static void reload(final Config config) {
    if (config.equals(current))
      return;
    RedisClient next = RedisClient.builder().hostAndPort(config.host(), config.port()).clientConfig(DefaultJedisClientConfig.builder().password(config.password() == null || config.password().isEmpty() ? null : config.password()).build()).build();
    try {
      next.ping();
    } catch (RuntimeException e) {
      next.close();
      throw e;
    }
    RedisClient old = client;
    client = next;
    current = config;
    if (old != null)
      old.close();
  }

  public static RedisClient connection() {
    RedisClient c = client;
    if (c == null)
      throw new IllegalStateException("Redis not initialized.");
    return c;
  }

  public static void close() {
    RedisClient c = client;
    if (c != null)
      c.close();
    client = null;
    current = null;
  }

  public record Config(String host, int port, String password) {}
}
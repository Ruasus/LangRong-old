package me.ruasus.lrvanish.velocity.managers;

import java.util.UUID;
import java.util.concurrent.TimeUnit;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;


import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.managers.BaseYML;
public class CacheManager {
  private static volatile Cache<UUID, Boolean> vanished;

  public static Boolean getVanished(UUID uuid) {
    return vanished.getIfPresent(uuid);
  }

  public static void putVanished(UUID uuid, boolean value) {
    vanished.put(uuid, value);
  }

  public static void reload(BasePlugin plugin, boolean invalidate) {
    Cache<UUID, Boolean> old = vanished;
    vanished = Caffeine.newBuilder().expireAfterWrite(BaseYML.getLong(plugin, "config", "cache_timeout.vanished"), TimeUnit.SECONDS).build();
    if (old != null && !invalidate)
      vanished.putAll(old.asMap());
  }
}
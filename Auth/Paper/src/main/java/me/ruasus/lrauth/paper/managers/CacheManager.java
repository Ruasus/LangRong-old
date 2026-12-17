package me.ruasus.lrauth.paper.managers;

import java.util.Collection;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.TimeUnit;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;

import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.managers.BaseYML;

public class CacheManager {
  private static final ConcurrentHashMap<UUID, Integer> bans = new ConcurrentHashMap<>();
  private static final ConcurrentSkipListMap<String, String> names = new ConcurrentSkipListMap<>();
  private static volatile Cache<UUID, Optional<String>> passwords;

  public static int nextBan(UUID uuid) {
    return bans.merge(uuid, 1, Integer::sum) - 1;
  }

  public static Collection<String> getNames(String prefix) {
    return names.subMap(prefix, prefix + Character.MAX_VALUE).values();
  }

  public static void putName(String name) {
    if (name != null)
      names.put(CoreUtils.lower(name), name);
  }

  public static Optional<String> getPassword(UUID uuid) {
    return passwords.getIfPresent(uuid);
  }

  public static void putPassword(UUID uuid, String password) {
    passwords.put(uuid, Optional.ofNullable(password));
  }

  public static void enable(BasePlugin plugin) {
    Bukkit.getScheduler().runTaskAsynchronously(plugin, () -> {
    for (OfflinePlayer oPlayer : Bukkit.getOfflinePlayers())
      putName(oPlayer.getName());
  });
  }

  public static void reload(BasePlugin plugin, boolean invalidate) {
    Cache<UUID, Optional<String>> old = passwords;
    passwords = Caffeine.newBuilder().expireAfterWrite(BaseYML.getLong(plugin, "config", "cache_timeout.password"), TimeUnit.SECONDS).build();
    if (old != null && !invalidate)
      passwords.putAll(old.asMap());
  }
}
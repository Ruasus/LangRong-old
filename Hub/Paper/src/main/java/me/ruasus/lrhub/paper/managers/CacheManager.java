package me.ruasus.lrhub.paper.managers;

import java.util.HashSet;
import java.util.Set;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.file.FileConfiguration;

import me.ruasus.lrcore.paper.BasePlugin;

public class CacheManager {
  public static volatile WorldDisabled worldDisabled = new WorldDisabled(Set.of(), Set.of());

  public record WorldDisabled(Set<String> worlds, Set<String> disabled) {}

  public static void reload(BasePlugin plugin) {
    FileConfiguration config = plugin.configs.get("config");
    ConfigurationSection section = config.getConfigurationSection("disable");
    Set<String> disabled = new HashSet<>();
    for (String key : section.getKeys(false))
      if (section.getBoolean(key))
        disabled.add(key);
    worldDisabled = new WorldDisabled(Set.copyOf(config.getStringList("worlds")), Set.copyOf(disabled));
  }
}
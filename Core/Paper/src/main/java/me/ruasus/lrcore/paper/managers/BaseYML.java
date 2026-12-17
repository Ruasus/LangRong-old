// package me.ruasus.lrcore.paper.managers;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.configuration.file.YamlConfiguration;

import me.ruasus.lrcore.common.managers.CoreYML;
import me.ruasus.lrcore.paper.BasePlugin;

public class BaseYML {
  private static void apply(YamlConfiguration user, String path, Object value) {
    if (value == CoreYML.SECTION) {
      user.set(path, null);
      user.createSection(path);
    } else
      user.set(path, value);
  }

  private static Map<String, Object> flat(ConfigurationSection yml) {
    Map<String, Object> map = new LinkedHashMap<>();
    yml.getValues(true).forEach((key, value) -> {
      if (value instanceof ConfigurationSection)
        map.put(key, CoreYML.SECTION);
      else if (value != null)
        map.put(key, value);
    });
    return map;
  }

  public static boolean getBoolean(BasePlugin plugin, String name, String path) {
    return plugin.configs.get(name).getBoolean(path);
  }

  public static int getInt(BasePlugin plugin, String name, String path) {
    return plugin.configs.get(name).getInt(path);
  }

  public static long getLong(BasePlugin plugin, String name, String path) {
    return plugin.configs.get(name).getLong(path);
  }

  public static String getString(BasePlugin plugin, String name, String path) {
    return plugin.configs.get(name).getString(path);
  }

  private static YamlConfiguration reset(BasePlugin plugin, String name, File file) {
    try {
      CoreYML.backup(file.toPath(), "broken", true);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    if (plugin.getResource(name) == null)
      return new YamlConfiguration();
    plugin.saveResource(name, false);
    return YamlConfiguration.loadConfiguration(file);
  }

  private static void sync(BasePlugin plugin, String name, File file, YamlConfiguration user) {
    YamlConfiguration def;
    try (InputStream res = plugin.getResource(name)) {
      if (res == null)
        return;
      def = YamlConfiguration.loadConfiguration(new InputStreamReader(res, StandardCharsets.UTF_8));
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    Map<String, Object> current = flat(user);
    CoreYML.Result r = CoreYML.sync(flat(def), current, plugin.dynamic(name), plugin.enums(name));
    if (!r.dirty())
      return;
    Set<String> touched = new HashSet<>(r.added());
    touched.addAll(r.resets());
    try {
      if (file.length() > 0)
        CoreYML.backup(file.toPath(), r.resets().isEmpty() ? "old" : "broken", false);
      for (Map.Entry<String, Object> e : current.entrySet())
        if (touched.contains(e.getKey()))
          apply(user, e.getKey(), e.getValue());
      user.save(file);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static YamlConfiguration read(BasePlugin plugin, String name, File file) {
    if (!file.exists() && plugin.getResource(name) != null)
      plugin.saveResource(name, false);
    YamlConfiguration yml = new YamlConfiguration(); 
    if (!file.exists())
      return yml;
    try {
      yml.load(file);
    } catch (InvalidConfigurationException e) {
      return reset(plugin, name, file);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    sync(plugin, name, file, yml);
    return yml;
  }

  public static void loadYML(BasePlugin plugin, Map<String, FileConfiguration> target, String name) {
    File file = new File(plugin.getDataFolder(), name);
    if (name.endsWith(".yml")) {
      target.put(name.substring(0, name.length() - 4), read(plugin, name, file));
    } else {
      if (!file.exists())
        file.mkdirs();
      loadDir(plugin, target, file, name);
    }
  }

  private static void loadDir(BasePlugin plugin, Map<String, FileConfiguration> target, File file, String path) {
    File[] files = file.listFiles();
    if (files == null)
      return;
    for (File f : files) {
      String fileName = f.getName();
      if (f.isDirectory())
        loadDir(plugin, target, f, path + "/" + fileName);
      else if (fileName.endsWith(".yml"))
        target.put(path + "/" + fileName.substring(0, fileName.length() - 4), read(plugin, path + "/" + fileName, f));
    }
  }

  public static void reload(BasePlugin plugin) {
    Map<String, FileConfiguration> next = new HashMap<>();
    loadYML(plugin, next, "message.yml");
    String[] extras = plugin.extraYML();
    if (extras != null)
      for (String ex : extras)
        loadYML(plugin, next, ex);
    plugin.configs = Map.copyOf(next);
  }
}
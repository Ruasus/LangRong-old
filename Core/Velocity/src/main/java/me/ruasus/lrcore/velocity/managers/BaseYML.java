package me.ruasus.lrcore.velocity.managers;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.spongepowered.configurate.CommentedConfigurationNode;
import org.spongepowered.configurate.ConfigurateException;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.yaml.NodeStyle;
import org.spongepowered.configurate.yaml.YamlConfigurationLoader;

import me.ruasus.lrcore.common.managers.CoreYML;
import me.ruasus.lrcore.velocity.BasePlugin;

public class BaseYML {
  private static YamlConfigurationLoader loader(File file) {
    return YamlConfigurationLoader.builder().file(file).nodeStyle(NodeStyle.BLOCK).build();
  }

  private static Map<String, Object> flat(CommentedConfigurationNode root) {
    Map<String, Object> map = new LinkedHashMap<>();
    flat(map, "", root);
    return map;
  }

  private static void flat(Map<String, Object> map, String prefix, CommentedConfigurationNode node) {
    for (Map.Entry<Object, CommentedConfigurationNode> entry : node.childrenMap().entrySet()) {
      String path = prefix + entry.getKey();
      CommentedConfigurationNode child = entry.getValue();
      Object value = child.raw();
      if (child.isMap()) {
        map.put(path, CoreYML.SECTION);
        flat(map, path + ".", child);
      } else if (value != null)
        map.put(path, value);
    }
  }

  private static void apply(CommentedConfigurationNode user, String path, Object value) {
    node(user, path).raw(value == CoreYML.SECTION ? Map.of() : value);
  }

  private static void copy(URL resource, File file) throws IOException {
    if (resource == null)
      return;
    file.getParentFile().mkdirs();
    try (InputStream in = resource.openStream()) {
      Files.copy(in, file.toPath());
    }
  }

  private static void sync(BasePlugin plugin, String name, URL resource, File file, CommentedConfigurationNode user) throws IOException {
    if (resource == null)
      return;
    CommentedConfigurationNode def = YamlConfigurationLoader.builder().url(resource).build().load();
    Map<String, Object> current = flat(user);
    CoreYML.Result result = CoreYML.sync(flat(def), current, plugin.dynamic(name), plugin.enums(name));
    if (!result.dirty())
      return;
    Set<String> touched = new HashSet<>(result.added());
    touched.addAll(result.resets());
    if (file.length() > 0)
      CoreYML.backup(file.toPath(), result.resets().isEmpty() ? "old" : "broken", false);
    for (Map.Entry<String, Object> entry : current.entrySet())
      if (touched.contains(entry.getKey()))
        apply(user, entry.getKey(), entry.getValue());
    loader(file).save(user);
  }

  private static CommentedConfigurationNode read(BasePlugin plugin, String name, File file) {
    URL resource = plugin.getClass().getClassLoader().getResource(name);
    try {
      if (!file.exists())
        copy(resource, file);
      CommentedConfigurationNode user;
      try {
        user = loader(file).load();
      } catch (ConfigurateException e) {
        CoreYML.backup(file.toPath(), "broken", true);
        copy(resource, file);
        return loader(file).load();
      }
      sync(plugin, name, resource, file, user);
      return user;
    } catch (IOException e) {
      throw new RuntimeException("Failed to load " + name, e);
    }
  }

  public static CommentedConfigurationNode node(CommentedConfigurationNode yml, String path) {
    return yml.node((Object[]) path.split("\\."));
  }

  public static <T> List<T> getList(CommentedConfigurationNode yml, String path, Class<T> type) {
    try {
      List<T> list = node(yml, path).getList(type);
      return list != null ? list : List.of();
    } catch (SerializationException e) {
      throw new RuntimeException("Failed to read list: " + path, e);
    }
  }

  public static boolean getBoolean(BasePlugin plugin, String name, String path) {
    return node(plugin.configs.get(name), path).getBoolean();
  }

  public static int getInt(BasePlugin plugin, String name, String path) {
    return node(plugin.configs.get(name), path).getInt();
  }

  public static long getLong(BasePlugin plugin, String name, String path) {
    return node(plugin.configs.get(name), path).getLong();
  }

  public static String getString(BasePlugin plugin, String name, String path) {
    return node(plugin.configs.get(name), path).getString();
  }

  public static void loadYML(BasePlugin plugin, Map<String, CommentedConfigurationNode> target, String name) {
    File file = plugin.dataDir.resolve(name).toFile();
    if (name.endsWith(".yml")) {
      target.put(name.substring(0, name.length() - 4), read(plugin, name, file));
    } else {
      file.mkdirs();
      loadDir(plugin, target, file, name);
    }
  }

  private static void loadDir(BasePlugin plugin, Map<String, CommentedConfigurationNode> target, File file, String path) {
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
    Map<String, CommentedConfigurationNode> next = new HashMap<>();
    loadYML(plugin, next, "message.yml");
    String[] extras = plugin.extraYML();
    if (extras != null)
      for (String ex : extras)
        loadYML(plugin, next, ex);
    plugin.configs = Map.copyOf(next);
  }
}
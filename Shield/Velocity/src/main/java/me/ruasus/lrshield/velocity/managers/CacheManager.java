package me.ruasus.lrshield.velocity.managers;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import org.spongepowered.configurate.CommentedConfigurationNode;

import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.managers.BaseYML;

public class CacheManager {
  private static volatile Map<String, List<String>> global;
  private static volatile Map<String, Map<String, List<String>>> servers;
  public static volatile Predicate<String> authCommand = cmd -> false;

  public static void reload(BasePlugin plugin) {
    Map<String, List<String>> g = new HashMap<>();
    Map<String, Map<String, List<String>>> s = new HashMap<>();
    CommentedConfigurationNode groups = plugin.configs.get("groups");
      for (Object groupKey : groups.childrenMap().keySet()) {
        String group = groupKey.toString();
        g.put(group, BaseYML.getList(groups.node(group), "global", String.class));
        CommentedConfigurationNode sec = groups.node(group, "servers");
        if (!sec.virtual()) {
          Map<String, List<String>> msrv = new HashMap<>();
          for (Object srvKey : sec.childrenMap().keySet()) {
            String srv = srvKey.toString();
            msrv.put(CoreUtils.lower(srv), BaseYML.getList(sec, srv, String.class));
          }
          s.put(group, msrv);
        }
      }
      CacheManager.global = g;
      CacheManager.servers = s;
  }

  public static List<String> global(String group) {
    return global.getOrDefault(group, List.of());
  }

  public static Set<String> globalKeys() {
    return global.keySet();
  }

  public static List<String> server(String group, String server) {
    Map<String, List<String>> m = servers.get(group);
    return m == null ? List.of() : m.getOrDefault(CoreUtils.lower(server), List.of());
  }
}
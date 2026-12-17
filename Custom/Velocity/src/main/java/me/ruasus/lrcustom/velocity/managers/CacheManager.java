package me.ruasus.lrcustom.velocity.managers;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import com.velocitypowered.api.proxy.Player;
import org.spongepowered.configurate.CommentedConfigurationNode;

import me.ruasus.lrcore.common.managers.CorePerms;
import me.ruasus.lrcore.velocity.BasePlugin;

public class CacheManager {
  public record Profile(String name, String header, String content, String footer) {}

  public record Tablist(boolean enabled, int interval, List<Profile> profiles, Profile fallback) {}

  public static volatile Tablist tablist = new Tablist(false, 1, List.of(), null);

  public static Profile profile(Tablist tablist, Player player) {
    for (Profile profile : tablist.profiles())
      if (CorePerms.has(player::hasPermission, "langrong.group." + profile.name()))
        return profile;
    return tablist.fallback();
  }

  public static void reload(BasePlugin plugin) {
    CommentedConfigurationNode root = plugin.configs.get("config").node("tablist");
    String defaultHeader = root.node("default_header").getString();
    String defaultContent = root.node("default_content").getString();
    String defaultFooter = root.node("default_footer").getString();
    Set<Object> names = new LinkedHashSet<>();
    for (String section : List.of("headers", "contents", "footers"))
      names.addAll(root.node(section).childrenMap().keySet());
    List<Profile> profiles = new ArrayList<>();
    for (Object name : names)
      profiles.add(new Profile(
        name.toString(),
        root.node("headers", name).getString(defaultHeader),
        root.node("contents", name).getString(defaultContent),
        root.node("footers", name).getString(defaultFooter)
      ));
    tablist = new Tablist(
      root.node("enable").getBoolean(),
      Math.max(1, root.node("refresh_interval").getInt()),
      List.copyOf(profiles),
      new Profile("default", defaultHeader, defaultContent, defaultFooter)
    );
  }
}
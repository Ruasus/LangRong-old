package me.ruasus.lrcore.paper.managers;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Level;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.pointer.Pointered;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.kyori.adventure.title.Title;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;

import me.ruasus.lrcore.api.events.servers.LRMessageServerEvent;
import me.ruasus.lrcore.common.events.servers.BaseLRMessageServerEvent;
import me.ruasus.lrcore.common.managers.CoreMessage;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;

public final class BaseMessage extends CoreMessage {
  public static Optional<Component> parse(FileConfiguration yml, String path, Pointered target, TagResolver... tags) {
    return parse(yml.getString(path), yml.getString("prefix"), target, tags);
  }

  public static Optional<Component> parse(FileConfiguration yml, String path, TagResolver... tags) {
    return parse(yml.getString(path), yml.getString("prefix"), tags);
  }

  private static void sendServer(Boolean staff, Component component) {
    List<BasePlayer> playerList = new ArrayList<>();
    for (Player player : Bukkit.getOnlinePlayers()) {
      if (staff != null && player.hasPermission("langrong.*") != staff)
        continue;
      BasePlayer lp = BaseCache.getPlayer(player);
      if (lp != null)
        playerList.add(lp);
    }
    CoreUtils.post(LRMessageServerEvent.class, () -> new BaseLRMessageServerEvent(playerList));
    for (BasePlayer lp : playerList)
      lp.getSession().sendMessage(component);
  }

  public static void log(BasePlugin plugin, Level level, Object... args) {
    plugin.getLogger().log(level, logOut(args), logErr(args));
  }

  public static void broadcast(BasePlugin plugin, Audience source, Boolean staff, String path, TagResolver... tags) {
    parse(plugin.configs.get("message"), path, source, tags).ifPresent(c -> {
      plugin.getServer().getConsoleSender().sendMessage(c);
      sendServer(staff, c);
    });
  }

  public static void kick(BasePlugin plugin, Player player, String path, TagResolver... tags) {
    player.kick(parse(plugin.configs.get("message"), path, player, tags).orElse(Component.empty()));
  }

  public static void send(BasePlugin plugin, Audience audience, String path, TagResolver... tags) {
    parse(plugin.configs.get("message"), path, audience, tags).ifPresent(audience::sendMessage);
  }

  public static void send(BasePlugin plugin, String path) {
    parse(plugin.configs.get("message"), path).ifPresent(c -> plugin.getServer().getConsoleSender().sendMessage(deserialize("<white>[<b><gradient:#00FF00:#AAFFAA>" + plugin.getName() + "<reset><white>] ").append(c)));
  }

  public static void sendTitle(BasePlugin plugin, Player player, String path, TagResolver... tags) {
    FileConfiguration yml = plugin.configs.get("message");
    player.showTitle(Title.title(
      parse(yml, path + ".main", player, tags).orElse(Component.empty()),
      parse(yml, path + ".sub", player, tags).orElse(Component.empty()),
      Title.Times.times(duration(yml, path + ".fade_in"), duration(yml, path + ".stay"), duration(yml, path + ".fade_out"))
    ));
  }

  private static Duration duration(FileConfiguration yml, String path) {
    return Duration.ofMillis((long) (yml.getDouble(path) * 1000));
  }
}
package me.ruasus.lrcore.velocity.managers;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;
import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.pointer.Pointered;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.slf4j.event.Level;
import org.spongepowered.configurate.CommentedConfigurationNode;

import me.ruasus.lrcore.api.events.servers.LRMessageServerEvent;
import me.ruasus.lrcore.common.events.servers.BaseLRMessageServerEvent;
import me.ruasus.lrcore.common.managers.CoreMessage;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;

public final class BaseMessage extends CoreMessage {
  public static Optional<Component> parse(CommentedConfigurationNode yml, String path, Pointered target, TagResolver... tags) {
    return parse(BaseYML.node(yml, path).getString(), yml.node("prefix").getString(), target, tags);
  }

  public static Optional<Component> parse(CommentedConfigurationNode yml, String path, TagResolver... tags) {
    return parse(BaseYML.node(yml, path).getString(), yml.node("prefix").getString(), tags);
  }

  public static void log(BasePlugin plugin, Level level, Object... args) {
    plugin.logger.atLevel(level).setCause(logErr(args)).log(logOut(args));
  }

  public static void broadcast(BasePlugin plugin, Audience source, List<RegisteredServer> servers, Boolean staff, String path, TagResolver... tags) {
    parse(plugin.configs.get("message"), path, source, tags).ifPresent(c -> {
      plugin.proxy.getConsoleCommandSource().sendMessage(c);
      for (RegisteredServer server : servers)
        sendServer(server, null, staff, c);
    });
  }

  public static void broadcast(BasePlugin plugin, Player player, Boolean staff, String path, TagResolver... tags) {
    player.getCurrentServer().ifPresent(s -> broadcast(plugin, player, List.of(s.getServer()), staff, path, tags));
  }

  public static void send(BasePlugin plugin, Audience audience, String path, TagResolver... tags) {
    parse(plugin.configs.get("message"), path, audience, tags).ifPresent(audience::sendMessage);
  }

  public static void send(BasePlugin plugin, String path) {
    parse(plugin.configs.get("message"), path).ifPresent(c -> plugin.proxy.getConsoleCommandSource().sendMessage(deserialize("<white>[<b><gradient:#00FF00:#AAFFAA>" + plugin.name + "<reset><white>] ").append(c)));
  }

  public static void sendServer(BasePlugin plugin, Audience source, Player player, Boolean staff, String path, TagResolver... tags) {
    player.getCurrentServer().ifPresent(s -> parse(plugin.configs.get("message"), path, source, tags).ifPresent(c -> sendServer(s.getServer(), player, staff, c)));
  }

  public static void sendServer(BasePlugin plugin, Player player, Boolean staff, String path, TagResolver... tags) {
    sendServer(plugin, player, player, staff, path, tags);
  }

  private static void sendServer(RegisteredServer server, Player target, Boolean staff, Component component) {
    List<BasePlayer> playerList = new ArrayList<>();
    for (Player player : server.getPlayersConnected()) {
      BasePlayer lp = BaseCache.getPlayer(player);
      if (lp != null && (staff == null || player == target || player.hasPermission("langrong.*") == staff))
        playerList.add(lp);
    }
    CoreUtils.post(LRMessageServerEvent.class, () -> new BaseLRMessageServerEvent(playerList));
    for (BasePlayer lp : playerList)
      lp.getSession().sendMessage(component);
  }
}
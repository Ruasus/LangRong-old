package me.ruasus.lrcustom.velocity.managers;

import java.util.ArrayList;
import java.util.List;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcore.velocity.classes.BaseServer;
import me.ruasus.lrcore.velocity.managers.BaseMessage;

public class UtilsManager {
  public static void announceJoin(BasePlugin plugin, BasePlayer lp) {
    BaseServer newServer = lp.getNewServer();
    if (newServer == null)
      return;
    BaseServer oldServer = lp.getOldServer();
    List<RegisteredServer> servers = new ArrayList<>(2);
    if (oldServer != null)
      servers.add(oldServer.getSession());
    servers.add(newServer.getSession());
    boolean vanished = lp.vanished() == Boolean.TRUE;
    String base = oldServer != null ? "switch" : "join";
    BaseMessage.broadcast(plugin, lp.getSession(), servers, vanished ? true : null, "sender.message." + (vanished ? "silent_" + base : base));
  }

  public static void announceQuit(BasePlugin plugin, Player player, boolean vanished) {
    BaseMessage.broadcast(plugin, player, vanished ? true : null, "sender.message." + (vanished ? "silent_leave" : "quit"));
  }
}
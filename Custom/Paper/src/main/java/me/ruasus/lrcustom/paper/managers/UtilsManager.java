package me.ruasus.lrcustom.paper.managers;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public class UtilsManager {
    public static void announceJoin(BasePlugin plugin, BasePlayer lp) {
      boolean vanished = lp.vanished() == Boolean.TRUE;
      BaseMessage.broadcast(plugin, lp.getSession(), vanished ? true : null, "sender.message." + (vanished ? "silent_join" : "join"));
    }

    public static void announceQuit(BasePlugin plugin, BasePlayer lp) {
      boolean vanished = lp.vanished() == Boolean.TRUE;
      BaseMessage.broadcast(plugin, lp.getSession(), vanished ? true : null, "sender.message." + (vanished ? "silent_leave" : "quit"));
    }
}
package me.ruasus.lrcore.paper.classes;

import org.bukkit.Bukkit;
import org.bukkit.Server;
import org.bukkit.entity.Player;

import me.ruasus.lrcore.common.classes.CoreServer;

public class BaseServer extends CoreServer<Server, Player> {
  public BaseServer(String id) {
    super(Bukkit.getServer(), id);
  }
}
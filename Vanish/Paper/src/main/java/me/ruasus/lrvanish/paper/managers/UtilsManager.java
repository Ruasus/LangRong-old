package me.ruasus.lrvanish.paper.managers;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.managers.BaseCache;

public class UtilsManager {
  private static boolean see(Player viewer, BasePlayer viewerLP, BasePlayer targetLP) {
    if (!viewerLP.authed() || !targetLP.authed())
      return false;
    return targetLP.vanished() != Boolean.TRUE || viewer.hasPermission("langrong.vanish.bypass");
  }

  private static void apply(BasePlugin plugin, Player viewer, Player target, boolean visible) {
    if (visible)
      viewer.showPlayer(plugin, target);
    else
      viewer.hidePlayer(plugin, target);
  }

  public static void refresh(BasePlugin plugin, Player player, BasePlayer lp) {
    for (Player other : Bukkit.getOnlinePlayers()) {
      if (other == player)
        continue;
      BasePlayer olp = BaseCache.getPlayer(other);
      if (olp == null)
        continue;
      apply(plugin, player, other, see(player, lp, olp));
      apply(plugin, other, player, see(other, olp, lp));
    }
  }
}
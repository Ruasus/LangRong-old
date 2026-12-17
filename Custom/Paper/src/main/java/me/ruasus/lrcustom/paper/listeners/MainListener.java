package me.ruasus.lrcustom.paper.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import me.ruasus.lrcore.api.LRCore;
import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.listeners.BaseListener;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcustom.paper.hooks.lrauth._LRAuth;
import me.ruasus.lrcustom.paper.managers.UtilsManager;

public class MainListener extends BaseListener {
  public MainListener(BasePlugin plugin) {
    super(plugin, new _LRAuth(plugin));
  }

  @EventHandler
  public void onJoin(PlayerJoinEvent event) {
    event.joinMessage(null);
    LRCore core = LRProvider.get();
    if (core.proxy() || core.authRequested())
      return;
    UtilsManager.announceJoin(plugin, BaseCache.getPlayer(event.getPlayer()));
  }

  @EventHandler
  public void onQuit(PlayerQuitEvent event) {
    event.quitMessage(null);
    LRCore core = LRProvider.get();
    if (core.proxy())
      return;
    BasePlayer lp = BaseCache.getPlayer(event.getPlayer());
    if (!core.authRequested() || lp.authed())
      UtilsManager.announceQuit(plugin, lp);
  }
}
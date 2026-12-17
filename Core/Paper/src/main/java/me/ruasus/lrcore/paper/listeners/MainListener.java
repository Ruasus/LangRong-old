package me.ruasus.lrcore.paper.listeners;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.player.PlayerChangedWorldEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.apis.enums.CorePacket;
import me.ruasus.lrcore.common.hooks.luckperms._LuckPerms;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.managers.BaseCache;

public class MainListener extends BaseListener {
  public MainListener(BasePlugin plugin) {
    super(plugin, new _LuckPerms<>(plugin));
  }

  @EventHandler(priority = EventPriority.LOWEST)
  public void onPlayerChangedWorld(PlayerChangedWorldEvent event) {
    if (!LRProvider.get().proxy())
      return;
    Player player = event.getPlayer();
    plugin.send(player, CorePacket.WORLD, player.getWorld().getName());
  }

  @EventHandler(priority = EventPriority.LOWEST)
  public void onPlayerJoin(PlayerJoinEvent event) {
    BaseCache.putPlayer(event.getPlayer());
  }

  @EventHandler(priority = EventPriority.MONITOR)
  public void onPlayerQuit(PlayerQuitEvent event) {
    BaseCache.removePlayer(event.getPlayer());
  }
}
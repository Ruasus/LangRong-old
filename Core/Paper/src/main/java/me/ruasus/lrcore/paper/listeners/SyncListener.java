package me.ruasus.lrcore.paper.listeners;

import java.util.UUID;

import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.Plugin;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.apis.enums.CorePacket;
import me.ruasus.lrcore.common.apis.enums.SyncScope;
import me.ruasus.lrcore.common.sync.AbstractSyncRegistry;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.managers.BaseCache;

public class SyncListener extends AbstractSyncRegistry<Plugin> implements Listener {
  private final BasePlugin plugin;

  public SyncListener(BasePlugin plugin) {
    super(plugin.channel, uuid -> BaseCache.getPlayer(uuid), () -> BaseCache.players());
    this.plugin = plugin;
    plugin.getServer().getPluginManager().registerEvents(this, plugin);
  }

  @EventHandler
  public void onPluginDisable(PluginDisableEvent event) {
    unregisterAll(event.getPlugin());
  }

  @Override
  protected Plugin checkPlugin(Object plugin) {
    if (plugin instanceof Plugin basePlugin)
      return basePlugin;
    throw new IllegalArgumentException("Object " + plugin + " (" + plugin.getClass().getName() + ") is not a plugin.");
  }

  @Override
  protected boolean relay(UUID uuid, SyncScope scope, String target, String keyId) {
    Player player = plugin.getServer().getPlayer(uuid);
    if (player == null || !LRProvider.get().proxy())
      return false;
    plugin.send(player, CorePacket.SYNC, scope, target, keyId);
    return true;
  }
}
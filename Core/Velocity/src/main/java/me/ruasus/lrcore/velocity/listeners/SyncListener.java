package me.ruasus.lrcore.velocity.listeners;

import java.util.Optional;
import java.util.UUID;

import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;

import me.ruasus.lrcore.common.apis.enums.CorePacket;
import me.ruasus.lrcore.common.apis.enums.SyncScope;
import me.ruasus.lrcore.common.sync.AbstractSyncRegistry;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.managers.BaseCache;

public class SyncListener extends AbstractSyncRegistry<PluginContainer> {
  private final BasePlugin plugin;

  public SyncListener(BasePlugin plugin) {
    super(plugin.channel.getId(), uuid -> BaseCache.getPlayer(uuid), () -> BaseCache.players());
    this.plugin = plugin;
  }

  @Override
  protected PluginContainer checkPlugin(Object plugin) {
    if (plugin instanceof PluginContainer container)
      return container;
    return this.plugin.proxy.getPluginManager().fromInstance(plugin).orElseThrow(
      () -> new IllegalArgumentException("Object " + plugin + " (" + plugin.getClass().getName() + ") is not a plugin.")
    );
  }

  @Override
  protected boolean relay(UUID uuid, SyncScope scope, String target, String keyId) {
    Optional<ServerConnection> server = plugin.proxy.getPlayer(uuid).flatMap(Player::getCurrentServer);
    if (server.isEmpty())
      return false;
    plugin.send(server.get(), CorePacket.SYNC, scope, target, keyId);
    return true;
  }
}
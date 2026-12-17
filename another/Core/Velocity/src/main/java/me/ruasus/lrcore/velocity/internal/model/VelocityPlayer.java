package me.ruasus.lrcore.velocity.internal.model;

import java.util.UUID;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.util.GameProfile;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.utils.Avatars;
import me.ruasus.lrcore.common.internal.proxy.model.AbsPlayer;
import me.ruasus.lrcore.velocity.internal.plugin.CoreVelocity;
import net.kyori.adventure.text.Component;

public final class VelocityPlayer extends AbsPlayer<CoreVelocity> {
  public VelocityPlayer(CoreVelocity plugin, UUID uuid) {
    super(plugin, uuid);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean hasPermission(String permission) {
    Player player = getSession();
    return player != null && player.hasPermission(permission);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getName() {
    Player player = getSession();
    return player != null ? player.getUsername() : null;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getAvatar() {
    Player player = getSession();
    return Avatars.get(getUUID(), player != null ? player.getGameProfile().getProperties().stream().filter(property -> property.getName().equals("textures")).map(GameProfile.Property::getValue).findFirst().orElse(null) : null);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public LRServer getCurrentServer() {
    Player player = getSession();
    return player != null ? player.getCurrentServer().map(connection -> getPlugin().getServerManager().getServer(connection.getServerInfo().getName())).orElse(null) : null;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public long getPing() {
    Player player = getSession();
    return player != null ? player.getPing() : -1;
  }

  @Override
  public void sendMessage(Component message) {
    // TODO Later
  }

  private Player getSession() {
    return getPlugin().getBootstrap().getProxy().getPlayer(getUUID()).orElse(null);
  }
}
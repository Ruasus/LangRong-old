package me.ruasus.lrcore.bungeecord.internal.model;

import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.UUID;

import net.kyori.adventure.text.Component;
import net.md_5.bungee.api.ProxyServer;
import net.md_5.bungee.api.connection.ProxiedPlayer;
import net.md_5.bungee.api.connection.Server;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.bungeecord.internal.plugin.CoreBungeeCord;
import me.ruasus.lrcore.common.external.utils.Avatars;
import me.ruasus.lrcore.common.internal.proxy.model.AbsPlayer;

public final class BungeeCordPlayer extends AbsPlayer<CoreBungeeCord> {
  public BungeeCordPlayer(CoreBungeeCord plugin, UUID uuid) {
    super(plugin, uuid);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean hasPermission(String permission) {
    ProxiedPlayer player = getSession();
    return player != null && player.hasPermission(permission);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getName() {
    ProxiedPlayer player = getSession();
    return player != null ? player.getName() : null;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getAvatar() {
    ProxiedPlayer player = getSession();
    if (player == null)
      return Avatars.get(getUUID());
    try {
      Object pendingConnection = player.getPendingConnection();
      Field profileField = pendingConnection.getClass().getDeclaredField("loginProfile");
      profileField.setAccessible(true);
      Object profile = profileField.get(pendingConnection);
      if (profile == null)
        return Avatars.get(getUUID());
      return Avatars.get(getUUID(), Arrays.stream((Object[]) profile.getClass().getMethod("getProperties").invoke(profile)).filter(property -> {
        try {
          return property.getClass().getMethod("getName").invoke(property).equals("textures");
        } catch (ReflectiveOperationException e) {
          throw new IllegalStateException(e);
        }
      }).map(property -> {
        try {
          return (String) property.getClass().getMethod("getValue").invoke(property);
        } catch (ReflectiveOperationException e) {
          throw new IllegalStateException(e);
        }
      }).findFirst().orElse(null));
    } catch (ReflectiveOperationException e) {
      throw new IllegalStateException("Failed to retrieve player textures.", e);
    }
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public LRServer getCurrentServer() {
    ProxiedPlayer player = getSession();
    if (player == null)
      return null;
    Server server = player.getServer();
    return server != null ? getPlugin().getServerManager().getServer(server.getInfo().getName()) : null;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public long getPing() {
    ProxiedPlayer player = getSession();
    return player != null ? player.getPing() : -1;
  }

  @Override
  public void sendMessage(Component message) {
    // TODO Later
  }

  private ProxiedPlayer getSession() {
    return ProxyServer.getInstance().getPlayer(getUUID());
  }
}
package me.ruasus.lrcore.bukkit.internal.model;

import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.entity.Player;

import me.ruasus.lrcore.bukkit.internal.plugin.CoreBukkit;
import me.ruasus.lrcore.common.external.utils.Avatars;
import me.ruasus.lrcore.common.internal.backend.model.AbsPlayer;
import net.kyori.adventure.text.Component;

public final class BukkitPlayer extends AbsPlayer<CoreBukkit> {
  public BukkitPlayer(CoreBukkit plugin, UUID uuid) {
    super(plugin, uuid);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean hasPermission(String permission) {
    Player player = Bukkit.getPlayer(getUUID());
    return player != null && player.hasPermission(permission);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getName() {
    return getOfflinePlayer().getName();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getAvatar() {
    return Avatars.get(getUUID(), getOfflinePlayer().getPlayerProfile().getTextures().getSkin());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getWorld() {
    Player player = Bukkit.getPlayer(getUUID());
    return player != null ? player.getWorld().getName() : null;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public long getPing() {
    Player player = Bukkit.getPlayer(getUUID());
    return player != null ? player.getPing() : -1;
  }

  @Override
  public void sendMessage(Component message) {
    // TODO Later
  }

  private OfflinePlayer getOfflinePlayer() {
    return Bukkit.getOfflinePlayer(getUUID());
  }
}
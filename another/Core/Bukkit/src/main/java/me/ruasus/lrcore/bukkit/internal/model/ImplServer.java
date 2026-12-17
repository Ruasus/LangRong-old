package me.ruasus.lrcore.bukkit.internal.model;

import org.bukkit.Bukkit;
import org.bukkit.Server;

import me.ruasus.lrcore.common.internal.backend.model.AbsServer;

public final class ImplServer extends AbsServer<Server> {
  public ImplServer(String id) {
    super(Bukkit.getServer(), id);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final int getMaxPlayers() {
    return Bukkit.getMaxPlayers();
  }
}
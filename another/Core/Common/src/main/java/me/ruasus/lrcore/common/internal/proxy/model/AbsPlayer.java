package me.ruasus.lrcore.common.internal.proxy.model;

import java.util.UUID;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.internal.global.model.PurePlayer;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class AbsPlayer<P extends PureCore<?>> extends PurePlayer<P> {
  private volatile String previousServerId;
  private volatile String world;

  public AbsPlayer(P plugin, UUID uuid) {
    super(plugin, uuid);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRServer getPreviousServer() {
    String id = previousServerId;
    return id != null ? getPlugin().getServerManager().getServer(id) : null;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getWorld() {
    return world;
  }

  public final void setPreviousServerId(String value) {
    this.previousServerId = value;
  }

  public final void setWorld(String value) {
    this.world = value;
  }
}
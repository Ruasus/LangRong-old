package me.ruasus.lrcore.common.internal.global.model;

import java.util.UUID;

import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.common.external.model.AbsAudience;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class PurePlayer<P extends PureCore<?>> extends AbsAudience<P> implements LRPlayer {
  private final UUID uuid;

  public PurePlayer(P plugin, UUID uuid) {
    super(plugin);
    this.uuid = uuid;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final UUID getUUID() {
    return uuid;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getPrefix() {
    return getPlugin().getEventDispatcher().dispatchPlayerGetPrefix(this);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getSuffix() {
    return getPlugin().getEventDispatcher().dispatchPlayerGetSuffix(this);
  }
}
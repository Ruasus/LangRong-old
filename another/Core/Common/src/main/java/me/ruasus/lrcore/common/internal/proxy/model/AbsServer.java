package me.ruasus.lrcore.common.internal.proxy.model;

import me.ruasus.lrcore.common.internal.global.model.PureServer;

public abstract class AbsServer<S> extends PureServer<S> {
  private volatile int maxPlayer;

  public AbsServer(S session, String id) {
    super(session, id);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final int getMaxPlayers() {
    return maxPlayer;
  }

  public final void setMaxPlayers(int value) {
    this.maxPlayer = value;
  }
}
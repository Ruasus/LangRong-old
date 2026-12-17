package me.ruasus.lrcore.common.internal.global.event.player;

import me.ruasus.lrcore.api.event.player.LRPlayerGetSuffixEvent;
import me.ruasus.lrcore.api.model.LRPlayer;

public final class ImplLRPlayerGetSuffixEvent implements LRPlayerGetSuffixEvent {
  private final LRPlayer player;
  private volatile String value = "";
  private volatile boolean changed;

  public ImplLRPlayerGetSuffixEvent(final LRPlayer player) {
    this.player = player;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public LRPlayer getPlayer() {
    return player;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String value() {
    return value;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void value(String value) {
    this.value = value;
    this.changed = true;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean isChanged() {
    return changed;
  }
}
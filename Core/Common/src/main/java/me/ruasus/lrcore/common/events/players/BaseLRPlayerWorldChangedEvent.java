package me.ruasus.lrcore.common.events.players;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.api.events.players.LRPlayerWorldChangedEvent;

public final class BaseLRPlayerWorldChangedEvent implements LRPlayerWorldChangedEvent {
  private final LRPlayer player;

  public BaseLRPlayerWorldChangedEvent(final LRPlayer player) {
    this.player = player;
  }

  @Override
  public LRPlayer getPlayer() {
    return player;
  }
}
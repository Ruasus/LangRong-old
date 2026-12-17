package me.ruasus.lrvanish.common.events.players;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrvanish.api.events.players.LRPlayerVanishChangedEvent;

public class BaseLRPlayerVanishChangedEvent implements LRPlayerVanishChangedEvent {
  private final LRPlayer player;
  private final boolean broadcast;
  private final Cause cause;

  public BaseLRPlayerVanishChangedEvent(LRPlayer player, boolean broadcast, Cause cause) {
    this.player = player;
    this.broadcast = broadcast;
    this.cause = cause;
  }

  @Override
  public LRPlayer getPlayer() {
    return player;
  }

  @Override
  public boolean broadcast() {
    return broadcast;
  }

  @Override
  public Cause getCause() {
    return cause;
  }
}
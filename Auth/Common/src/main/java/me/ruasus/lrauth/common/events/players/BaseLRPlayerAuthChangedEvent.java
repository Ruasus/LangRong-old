package me.ruasus.lrauth.common.events.players;

import me.ruasus.lrauth.api.events.players.LRPlayerAuthChangedEvent;
import me.ruasus.lrcore.api.classes.LRPlayer;

public class BaseLRPlayerAuthChangedEvent implements LRPlayerAuthChangedEvent {
  private final LRPlayer player;

  public BaseLRPlayerAuthChangedEvent(LRPlayer player) {
    this.player = player;
  }

  @Override
  public LRPlayer getPlayer() {
    return player;
  }
}
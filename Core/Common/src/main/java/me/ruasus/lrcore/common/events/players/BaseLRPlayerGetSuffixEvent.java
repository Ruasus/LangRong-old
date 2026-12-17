package me.ruasus.lrcore.common.events.players;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.api.events.players.LRPlayerGetSuffixEvent;

public final class BaseLRPlayerGetSuffixEvent implements LRPlayerGetSuffixEvent {
  private final LRPlayer player;
  private volatile String value = "";

  public BaseLRPlayerGetSuffixEvent(final LRPlayer player) {
    this.player = player;
  }

  @Override
  public LRPlayer getPlayer() {
    return player;
  }

  @Override
  public String value() {
    return value;
  }

  @Override
  public void value(String value) {
    this.value = value;
  }
}
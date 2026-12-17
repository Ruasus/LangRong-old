package me.ruasus.lrcore.api.event.player;

import me.ruasus.lrcore.api.event.LREvent;
import me.ruasus.lrcore.api.model.LRPlayer;

public interface LRPlayerGetSuffixEvent extends LREvent {
  LRPlayer getPlayer();

  String value();

  void value(String value);

  boolean isChanged();
}
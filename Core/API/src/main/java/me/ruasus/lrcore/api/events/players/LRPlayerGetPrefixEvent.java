package me.ruasus.lrcore.api.events.players;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.api.events.LREvent;

public interface LRPlayerGetPrefixEvent extends LREvent {
  LRPlayer getPlayer();

  String value();

  void value(String value);
}
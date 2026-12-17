package me.ruasus.lrvanish.api.events.players;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.api.events.LREvent;

public interface LRPlayerVanishChangedEvent extends LREvent {
  enum Cause {
    COMMAND,
    LOAD
  }

  LRPlayer getPlayer();

  boolean broadcast();

  Cause getCause();
}
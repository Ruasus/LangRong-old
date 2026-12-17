package me.ruasus.lrauth.api.events.players;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.api.events.LREvent;

public interface LRPlayerAuthChangedEvent extends LREvent {
  LRPlayer getPlayer();
}
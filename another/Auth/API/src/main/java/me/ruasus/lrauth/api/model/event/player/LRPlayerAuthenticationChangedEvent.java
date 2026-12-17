package me.ruasus.lrauth.api.model.event.player;

import me.ruasus.lrcore.api.event.LREvent;
import me.ruasus.lrcore.api.model.LRPlayer;

public interface LRPlayerAuthenticationChangedEvent extends LREvent {
  LRPlayer getPlayer();
}
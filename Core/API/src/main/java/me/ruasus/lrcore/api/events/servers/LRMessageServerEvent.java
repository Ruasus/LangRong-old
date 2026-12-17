package me.ruasus.lrcore.api.events.servers;

import java.util.List;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.api.events.LREvent;

public interface LRMessageServerEvent extends LREvent {
  List<? extends LRPlayer> getPlayerList();
}
package me.ruasus.lrcore.api.events.servers;

import java.util.List;

import me.ruasus.lrcore.api.classes.LRServer;
import me.ruasus.lrcore.api.events.LREvent;

public interface LRServersLoadedEvent extends LREvent {
  List<? extends LRServer<?>> getServers();
}
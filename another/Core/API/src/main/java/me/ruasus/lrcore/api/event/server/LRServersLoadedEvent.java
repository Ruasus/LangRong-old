package me.ruasus.lrcore.api.event.server;

import java.util.List;

import me.ruasus.lrcore.api.event.LREvent;
import me.ruasus.lrcore.api.model.LRServer;

public interface LRServersLoadedEvent extends LREvent {
  List<? extends LRServer> getServers();
}
package me.ruasus.lrcore.api.event.server;

import me.ruasus.lrcore.api.event.LREvent;
import me.ruasus.lrcore.api.model.LRServer;

public interface LRServerMetaChangedEvent extends LREvent {
  LRServer getServer();
}
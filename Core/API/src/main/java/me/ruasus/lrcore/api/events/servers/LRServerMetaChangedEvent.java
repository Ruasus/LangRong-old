package me.ruasus.lrcore.api.events.servers;

import me.ruasus.lrcore.api.classes.LRServer;
import me.ruasus.lrcore.api.events.LREvent;

public interface LRServerMetaChangedEvent extends LREvent {
  LRServer<?> getServer();
}
package me.ruasus.lrcore.common.events.servers;

import me.ruasus.lrcore.api.classes.LRServer;
import me.ruasus.lrcore.api.events.servers.LRServerMetaChangedEvent;

public final class BaseLRServerMetaChangedEvent implements LRServerMetaChangedEvent {
  private final LRServer<?> server;

  public BaseLRServerMetaChangedEvent(final LRServer<?> server) {
    this.server = server;
  }

  @Override
  public LRServer<?> getServer() {
    return server;
  }
}
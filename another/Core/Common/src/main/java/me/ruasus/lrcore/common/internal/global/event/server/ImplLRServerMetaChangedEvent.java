package me.ruasus.lrcore.common.internal.global.event.server;

import me.ruasus.lrcore.api.event.server.LRServerMetaChangedEvent;
import me.ruasus.lrcore.api.model.LRServer;

public final class ImplLRServerMetaChangedEvent implements LRServerMetaChangedEvent {
  private final LRServer server;

  public ImplLRServerMetaChangedEvent(final LRServer server) {
    this.server = server;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public LRServer getServer() {
    return server;
  }
}
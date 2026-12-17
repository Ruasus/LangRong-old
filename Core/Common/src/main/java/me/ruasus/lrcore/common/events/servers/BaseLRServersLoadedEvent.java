package me.ruasus.lrcore.common.events.servers;

import java.util.List;

import me.ruasus.lrcore.api.classes.LRServer;
import me.ruasus.lrcore.api.events.servers.LRServersLoadedEvent;

public final class BaseLRServersLoadedEvent implements LRServersLoadedEvent {
  private final List<? extends LRServer<?>> serverList;

  public BaseLRServersLoadedEvent(final List<? extends LRServer<?>> serverList) {
    this.serverList = serverList;
  }

  @Override
  public List<? extends LRServer<?>> getServers() {
    return serverList;
  }
}
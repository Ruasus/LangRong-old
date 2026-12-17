package me.ruasus.lrcore.api.model.manager.server;

import me.ruasus.lrcore.api.model.LRServer;

public interface LRServerManager {
  LRServer getServer(String id);
}
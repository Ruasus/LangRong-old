package me.ruasus.lrcore.api;

import me.ruasus.lrcore.api.event.EventBus;
import me.ruasus.lrcore.api.model.manager.player.LRPlayerManager;
import me.ruasus.lrcore.api.model.manager.plugin.AuthenticatePluginManager;
import me.ruasus.lrcore.api.model.manager.server.LRServerManager;
import me.ruasus.lrcore.api.platform.Platform;

public interface LRCore {
  Platform getPlatform();

  EventBus getEventBus();

  default AuthenticatePluginManager getAuthenticatePluginManager() {
    throw new UnsupportedOperationException("This method is only supported on backend platforms.");
  }

  LRPlayerManager getLRPlayerManager();

  LRServerManager getLRServerManager();
}
package me.ruasus.lrcore.common.internal.global.api;

import me.ruasus.lrcore.api.LRCore;
import me.ruasus.lrcore.api.event.EventBus;
import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.common.internal.global.api.imp.ImplPlatform;
import me.ruasus.lrcore.common.internal.global.model.manager.player.ImplLRPlayerManager;
import me.ruasus.lrcore.common.internal.global.model.manager.server.ImplLRServerManager;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class AbsAPIProvider<P extends PureCore<?>> implements LRCore {
  protected final P plugin;
  private final ImplPlatform platform;

  public AbsAPIProvider(P plugin) {
    this.platform = new ImplPlatform(plugin);
    this.plugin = plugin;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final Platform getPlatform() {
    return platform;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final EventBus getEventBus() {
    return plugin.getEventDispatcher().getEventBus();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final ImplLRPlayerManager getLRPlayerManager() {
    return plugin.getPlayerManager();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final ImplLRServerManager getLRServerManager() {
    return plugin.getServerManager();
  }
}
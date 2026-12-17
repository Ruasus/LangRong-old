package me.ruasus.lrcore.common.internal.global.plugin;

import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.internal.global.api.AbsAPIProvider;
import me.ruasus.lrcore.common.internal.global.api.ApiRegistrationUtil;
import me.ruasus.lrcore.common.internal.global.event.LRCoreEventDispatcher;
import me.ruasus.lrcore.common.internal.global.model.manager.player.ImplLRPlayerManager;
import me.ruasus.lrcore.common.internal.global.model.manager.server.ImplLRServerManager;

public abstract class PureCore<B extends LRPluginBootstrap> extends PureLRPlugin<B> {
  private AbsAPIProvider<?> apiProvider;
  private LRCoreEventDispatcher eventDispatcher;
  private ImplLRPlayerManager playerManager;
  private ImplLRServerManager serverManager;

  protected PureCore(B bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getPluginName() {
    return "LRCore";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String[] provideResources() {
    return new String[]{"config.yml"};
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPreEnable() {
    this.playerManager = new ImplLRPlayerManager();
    this.serverManager = new ImplLRServerManager();
    this.apiProvider = provideApiProvider();
    this.eventDispatcher = new LRCoreEventDispatcher(provideEventBus());
    ApiRegistrationUtil.register(apiProvider);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPostDisable() {
    ApiRegistrationUtil.unregister();
    this.eventDispatcher.getEventBus().close();
    this.eventDispatcher = null;
    this.apiProvider = null;
    this.serverManager = null;
    this.playerManager = null;
  }

  public final AbsAPIProvider<?> getApiProvider() {
    return apiProvider;
  }

  public final LRCoreEventDispatcher getEventDispatcher() {
    return eventDispatcher;
  }
  public final ImplLRPlayerManager getPlayerManager() {
    return playerManager;
  }

  public final ImplLRServerManager getServerManager() {
    return serverManager;
  }

  protected abstract AbsAPIProvider<?> provideApiProvider();
}
package me.ruasus.lrcore.common.internal.backend.plugin;

import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.internal.backend.api.ImplAPIProvider;
import me.ruasus.lrcore.common.internal.global.model.manager.plugin.ImplAuthenticatePluginManager;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class AbsCore<B extends LRPluginBootstrap> extends PureCore<B> {
  private ImplAuthenticatePluginManager authenticatePluginManager;

  protected AbsCore(B bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPreEnable() {
    super.onPreEnable();
    this.authenticatePluginManager = new ImplAuthenticatePluginManager();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPostDisable() {
    super.onPostDisable();
    this.authenticatePluginManager = null;
  }

  public final ImplAuthenticatePluginManager getAuthenticatePluginManager() {
    return authenticatePluginManager;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected final ImplAPIProvider provideApiProvider() {
    return new ImplAPIProvider(this);
  }
}
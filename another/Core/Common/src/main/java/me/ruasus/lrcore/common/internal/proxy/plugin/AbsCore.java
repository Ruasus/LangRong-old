package me.ruasus.lrcore.common.internal.proxy.plugin;

import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;
import me.ruasus.lrcore.common.internal.proxy.api.ImplAPIProvider;

public abstract class AbsCore<B extends LRPluginBootstrap> extends PureCore<B> {
  protected AbsCore(B bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected final ImplAPIProvider provideApiProvider() {
    return new ImplAPIProvider(this);
  }
}
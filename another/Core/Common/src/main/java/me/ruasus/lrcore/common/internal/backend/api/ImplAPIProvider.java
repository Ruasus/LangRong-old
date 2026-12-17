package me.ruasus.lrcore.common.internal.backend.api;

import me.ruasus.lrcore.api.model.manager.plugin.AuthenticatePluginManager;
import me.ruasus.lrcore.common.internal.backend.plugin.AbsCore;
import me.ruasus.lrcore.common.internal.global.api.AbsAPIProvider;

public class ImplAPIProvider extends AbsAPIProvider<AbsCore<?>> {
  public ImplAPIProvider(AbsCore<?> plugin) {
    super(plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public AuthenticatePluginManager getAuthenticatePluginManager() {
    return plugin.getAuthenticatePluginManager();
  }
}
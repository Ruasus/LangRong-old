package me.ruasus.lrauth.common.self.backend.plugin;

import me.ruasus.lrauth.common.self.all.plugin.PureAuth;
import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class AbsAuth<B extends LRPluginBootstrap> extends PureAuth<B> {
  protected AbsAuth(B bootstrap) {
    super(bootstrap);
  }

  @Override
  public void onPreEnable() {
    super.onPreEnable();
    LRProvider.get().getAuthenticatePluginManager().addPlugin(getPluginName());
  }

  @Override
  public void onPostDisable() {
    super.onPostDisable();
    LRProvider.get().getAuthenticatePluginManager().removePlugin(getPluginName());
  }
}
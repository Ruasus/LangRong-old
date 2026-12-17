package me.ruasus.lrauth.common.self.proxy;

import me.ruasus.lrauth.common.self.all.plugin.PureAuth;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class AbsAuth<B extends LRPluginBootstrap> extends PureAuth<B> {
  protected AbsAuth(B bootstrap) {
    super(bootstrap);
  }
}
package me.ruasus.lrcore.common.internal.proxy.api;

import me.ruasus.lrcore.common.internal.global.api.AbsAPIProvider;
import me.ruasus.lrcore.common.internal.proxy.plugin.AbsCore;

public class ImplAPIProvider extends AbsAPIProvider<AbsCore<?>> {
  public ImplAPIProvider(AbsCore<?> plugin) {
    super(plugin);
  }
}
package me.ruasus.lrcore.common.internal.global.api.imp;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.common.external.plugin.LRPlugin;

public final class ImplPlatform implements Platform {
  private final LRPlugin plugin;

  public ImplPlatform(LRPlugin plugin) {
    this.plugin = plugin;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Platform.Type getType() {
    return plugin.getBootstrap().getType();
  }
}
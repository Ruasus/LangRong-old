package me.ruasus.lrcore.bukkit.internal.plugin;

import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.bukkit.internal.event.BukkitEventBus;
import me.ruasus.lrcore.common.external.event.AbsEventBus;
import me.ruasus.lrcore.common.internal.backend.plugin.AbsCore;

public class CoreBukkit<B extends BukkitBootstrap> extends AbsCore<B> {
  public CoreBukkit(B bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected AbsEventBus<?, ?> provideEventBus() {
    return new BukkitEventBus(this);
  }
}
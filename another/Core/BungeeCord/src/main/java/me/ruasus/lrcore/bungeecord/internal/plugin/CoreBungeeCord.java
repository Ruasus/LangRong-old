package me.ruasus.lrcore.bungeecord.internal.plugin;

import me.ruasus.lrcore.bungeecord.external.plugin.bootstrap.BungeeCordBootstrap;
import me.ruasus.lrcore.bungeecord.internal.event.BungeeCordEventBus;
import me.ruasus.lrcore.common.external.event.AbsEventBus;
import me.ruasus.lrcore.common.internal.proxy.plugin.AbsCore;

public class CoreBungeeCord extends AbsCore<BungeeCordBootstrap> {
  public CoreBungeeCord(BungeeCordBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected AbsEventBus<?, ?> provideEventBus() {
    return new BungeeCordEventBus(this);
  }
}
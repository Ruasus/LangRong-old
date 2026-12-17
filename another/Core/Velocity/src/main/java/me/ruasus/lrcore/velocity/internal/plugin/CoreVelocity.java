package me.ruasus.lrcore.velocity.internal.plugin;

import me.ruasus.lrcore.common.external.event.AbsEventBus;
import me.ruasus.lrcore.common.internal.proxy.plugin.AbsCore;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;
import me.ruasus.lrcore.velocity.internal.event.VelocityEventBus;

public class CoreVelocity extends AbsCore<VelocityBootstrap> {
  public CoreVelocity(VelocityBootstrap bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected AbsEventBus<?, ?> provideEventBus() {
    return new VelocityEventBus(this);
  }
}
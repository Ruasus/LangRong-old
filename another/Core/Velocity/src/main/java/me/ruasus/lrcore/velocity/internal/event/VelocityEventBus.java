package me.ruasus.lrcore.velocity.internal.event;

import com.velocitypowered.api.plugin.PluginContainer;

import me.ruasus.lrcore.common.external.event.AbsEventBus;
import me.ruasus.lrcore.velocity.external.plugin.bootstrap.VelocityBootstrap;
import me.ruasus.lrcore.velocity.internal.plugin.CoreVelocity;

public class VelocityEventBus extends AbsEventBus<PluginContainer, VelocityBootstrap> {
  public VelocityEventBus(CoreVelocity plugin) {
    super(plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected PluginContainer checkPlugin(Object plugin) throws IllegalArgumentException {
    if (plugin instanceof PluginContainer pluginContainer)
      return pluginContainer;
    PluginContainer pluginContainer = getPlugin().getBootstrap().getProxy().getPluginManager().fromInstance(plugin).orElse(null);
    if (pluginContainer != null)
      return pluginContainer;
    throw new IllegalArgumentException("Object " + plugin + " (" + plugin.getClass().getName() + ") is not a plugin.");
  }
}
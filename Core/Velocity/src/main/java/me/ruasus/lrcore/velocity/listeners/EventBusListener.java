package me.ruasus.lrcore.velocity.listeners;

import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.ProxyServer;

import me.ruasus.lrcore.common.events.AbstractEventBus;

public class EventBusListener extends AbstractEventBus<PluginContainer> {
  private final ProxyServer proxy;

  public EventBusListener(ProxyServer proxy) {
    this.proxy = proxy;
  }

  @Override
  protected PluginContainer checkPlugin(Object plugin) {
    if (plugin instanceof PluginContainer container)
      return container;
    return proxy.getPluginManager().fromInstance(plugin).orElseThrow(
      () -> new IllegalArgumentException("Object " + plugin + " (" + plugin.getClass().getName() + ") is not a plugin.")
    );
  }
}
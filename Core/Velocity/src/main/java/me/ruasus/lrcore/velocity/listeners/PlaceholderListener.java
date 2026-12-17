package me.ruasus.lrcore.velocity.listeners;

import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.ProxyServer;

import me.ruasus.lrcore.common.placeholders.AbstractPlaceholderRegistry;

public class PlaceholderListener extends AbstractPlaceholderRegistry<PluginContainer> {
  private final ProxyServer proxy;

  public PlaceholderListener(ProxyServer proxy) {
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
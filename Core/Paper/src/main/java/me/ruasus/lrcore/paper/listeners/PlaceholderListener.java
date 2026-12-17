package me.ruasus.lrcore.paper.listeners;

import me.ruasus.lrcore.common.placeholders.AbstractPlaceholderRegistry;
import me.ruasus.lrcore.paper.BasePlugin;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.Plugin;

public class PlaceholderListener extends AbstractPlaceholderRegistry<Plugin> implements Listener {
  public PlaceholderListener(BasePlugin plugin) {
    plugin.getServer().getPluginManager().registerEvents(this, plugin);
  }

  @Override
  protected Plugin checkPlugin(Object plugin) {
    if (plugin instanceof Plugin basePlugin)
      return basePlugin;
    throw new IllegalArgumentException("Object " + plugin + " (" + plugin.getClass().getName() + ") is not a plugin.");
  }

  @EventHandler
  public void onPluginDisable(PluginDisableEvent event) {
    unregisterAll(event.getPlugin());
  }
}
package me.ruasus.lrcore.paper.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.Plugin;

import me.ruasus.lrcore.common.events.AbstractEventBus;
import me.ruasus.lrcore.paper.BasePlugin;

public class EventBusListener extends AbstractEventBus<Plugin> implements Listener {
  public EventBusListener(BasePlugin plugin) {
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
    unregisterHandlers(event.getPlugin());
  }
}
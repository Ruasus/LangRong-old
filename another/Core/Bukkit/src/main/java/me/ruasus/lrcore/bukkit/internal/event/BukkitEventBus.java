package me.ruasus.lrcore.bukkit.internal.event;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.plugin.Plugin;

import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.bukkit.internal.plugin.CoreBukkit;
import me.ruasus.lrcore.common.external.event.AbsEventBus;

public class BukkitEventBus extends AbsEventBus<Plugin, BukkitBootstrap> implements Listener {
  public BukkitEventBus(CoreBukkit plugin) {
    super(plugin);
    BukkitBootstrap bootstrap = plugin.getBootstrap();
    bootstrap.getServer().getPluginManager().registerEvents(this, bootstrap);
  }

  @EventHandler
  public void onPluginDisable(PluginDisableEvent event) {
    unregisterHandlers(event.getPlugin());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected Plugin checkPlugin(Object plugin) throws IllegalArgumentException {
    if (plugin instanceof Plugin p)
      return p;
    throw new IllegalArgumentException("Object " + plugin + " (" + plugin.getClass().getName() + ") is not a plugin.");
  }
}
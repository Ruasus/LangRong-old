package me.ruasus.lrcore.paper.listeners;

import java.util.HashMap;
import java.util.Map;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.server.PluginDisableEvent;
import org.bukkit.event.server.PluginEnableEvent;
import org.bukkit.plugin.PluginManager;

import me.ruasus.lrcore.common.hooks.Hook;
import me.ruasus.lrcore.paper.BasePlugin;

public abstract class BaseListener implements Listener {
  private final Map<String, Hook<BasePlugin>> hookMap = new HashMap<>();
  public final BasePlugin plugin;

  @SafeVarargs
  public BaseListener(BasePlugin plugin, Hook<BasePlugin>... hooks) {
    this.plugin = plugin;
    PluginManager pm = Bukkit.getPluginManager();
    pm.registerEvents(this, plugin);
    for (Hook<BasePlugin> hook : hooks) {
      String name = hook.getId();
      hookMap.put(name, hook);
      if (pm.isPluginEnabled(name))
        hook.enable();
    }
  }

  public void disable() {
    PluginManager pm = Bukkit.getPluginManager();
    for (Map.Entry<String, Hook<BasePlugin>> entry : hookMap.entrySet())
      if (pm.isPluginEnabled(entry.getKey()))
        entry.getValue().disable();
    hookMap.clear();
  }

  @EventHandler
  public void onPluginEnable(PluginEnableEvent event) {
    Hook<BasePlugin> hook = hookMap.get(event.getPlugin().getName());
    if (hook != null)
      hook.enable();
  }

  @EventHandler
  public void onPluginDisable(PluginDisableEvent event) {
    Hook<BasePlugin> hook = hookMap.get(event.getPlugin().getName());
    if (hook != null)
      hook.disable();
  }
}
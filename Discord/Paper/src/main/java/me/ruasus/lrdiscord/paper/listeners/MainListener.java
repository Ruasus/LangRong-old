package me.ruasus.lrdiscord.paper.listeners;

import org.bukkit.event.EventHandler;
import org.bukkit.event.server.ServerLoadEvent;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.listeners.BaseListener;
import me.ruasus.lrdiscord.paper.managers.WebhookManager;

public class MainListener extends BaseListener {
  public MainListener(BasePlugin plugin) {
    super(plugin);
  }

  @EventHandler
  public void onServerLoad(ServerLoadEvent event) {
    if (event.getType() == ServerLoadEvent.LoadType.STARTUP)
      WebhookManager.open(plugin);
  }
}
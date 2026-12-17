package me.ruasus.lrcore.velocity.listeners;

import java.io.IOException;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.PluginMessageEvent;
import com.velocitypowered.api.proxy.Player;

import me.ruasus.lrcore.common.managers.CoreBAIS;
import me.ruasus.lrcore.velocity.BasePlugin;

public abstract class BaseListener {
  public final BasePlugin plugin;

  public BaseListener(BasePlugin plugin) {
    this.plugin = plugin;
    plugin.proxy.getEventManager().register(plugin, this);
  }

  @Subscribe(priority = Short.MAX_VALUE)
  public void onPluginMessage(PluginMessageEvent event) {
    if (!plugin.channel.equals(event.getIdentifier()))
      return;
    event.setResult(PluginMessageEvent.ForwardResult.handled());
    if (event.getTarget() instanceof Player player)
      try (CoreBAIS in = new CoreBAIS(event.getData())) {
        onPacket(player, in);
      } catch (Exception e) {
        throw new RuntimeException("Failed to handle packet for player: " + player.getUsername(), e);
      }
  }

  protected void onPacket(Player player, CoreBAIS in) throws IOException {}
}
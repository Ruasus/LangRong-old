package me.ruasus.lrcore.paper.listeners;

import java.io.IOException;

import org.bukkit.entity.Player;
import org.bukkit.plugin.messaging.PluginMessageListener;

import me.ruasus.lrcore.common.managers.CoreBAIS;
import me.ruasus.lrcore.paper.BasePlugin;

public abstract class BaseByteListener implements PluginMessageListener {
  public final BasePlugin plugin;

  public BaseByteListener(BasePlugin plugin) {
    this.plugin = plugin;
  }

  @Override
  public final void onPluginMessageReceived(String channel, Player player, byte[] message) {
    try (CoreBAIS in = new CoreBAIS(message)) {
      onPacket(player, in);
    } catch (Exception e) {
      throw new RuntimeException("Failed to handle packet for player: " + player.getName(), e);
    }
  }

  protected void onPacket(Player player, CoreBAIS in) throws IOException {}
}
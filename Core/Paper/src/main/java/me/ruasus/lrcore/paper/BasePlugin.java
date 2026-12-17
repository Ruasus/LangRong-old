package me.ruasus.lrcore.paper;

import java.util.Map;
import java.util.logging.Level;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.bukkit.plugin.messaging.Messenger;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.events.servers.ServerProxyChangeEvent;
import me.ruasus.lrcore.common.apis.LRPlugin;
import me.ruasus.lrcore.common.managers.CoreBAOS;
import me.ruasus.lrcore.paper.listeners.BaseByteListener;
import me.ruasus.lrcore.paper.listeners.BaseListener;
import me.ruasus.lrcore.paper.managers.BaseMessage;
import me.ruasus.lrcore.paper.managers.BaseYML;

public abstract class BasePlugin extends JavaPlugin implements LRPlugin {
  public final String channel = "ruasus:" + getClass().getPackageName().split("\\.")[2].replaceFirst("^lr", "");
  public volatile Map<String, FileConfiguration> configs = Map.of();
  private BaseListener listener;
  private BaseByteListener byteListener;

  private void syncChannel() {
    Messenger msg = getServer().getMessenger();
    if (LRProvider.get().proxy()) {
      if (byteListener == null)
        byteListener = getByteListener();
      boolean out = hasOutgoing();
      boolean outRegistered = msg.isOutgoingChannelRegistered(this, channel);
      if (out && !outRegistered)
        msg.registerOutgoingPluginChannel(this, channel);
      else if (!out && outRegistered)
        msg.unregisterOutgoingPluginChannel(this, channel);
      if (byteListener != null && !msg.isIncomingChannelRegistered(this, channel))
        msg.registerIncomingPluginChannel(this, channel, byteListener);
    } else {
      msg.unregisterIncomingPluginChannel(this, channel);
      msg.unregisterOutgoingPluginChannel(this, channel);
      byteListener = null;
    }
  }

  public final void reload() {
    BaseYML.reload(this);
    onReload();
    syncChannel();
    onReloaded();
  }

  @Override
  public final void onEnable() {
    onBat();
    listener = getListener();
    reload();
    LRProvider.get().getEventBus().subscribe(this, ServerProxyChangeEvent.class, event -> syncChannel());
    BaseMessage.send(this, "server.message.plugin_enabled");
  }

  @Override
  public final void onDisable() {
    if (listener != null) {
      listener.disable();
      listener = null;
    }
    onTat();
    BaseMessage.send(this, "server.message.plugin_disabled");
  }

  public final void send(Player player, Object... args) {
    if (hasOutgoing())
      if (LRProvider.get().proxy())
        player.sendPluginMessage(this, channel, CoreBAOS.from(args));
      else
        BaseMessage.log(this, Level.WARNING, "proxy is disabled:", args.length > 0 ? args[0] : "?");
  }

  public BaseListener getListener() {
    return null;
  }

  public BaseByteListener getByteListener() {
    return null;
  }

  public boolean hasOutgoing() {
    return false;
  }
}
package me.ruasus.lrcore.velocity;

import java.nio.file.Path;
import java.util.Map;

import com.google.inject.Inject;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ProxyServer;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.messages.MinecraftChannelIdentifier;
import org.slf4j.Logger;
import org.spongepowered.configurate.CommentedConfigurationNode;

import me.ruasus.lrcore.common.apis.LRPlugin;
import me.ruasus.lrcore.common.hooks.Hook;
import me.ruasus.lrcore.common.managers.CoreBAOS;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.velocity.listeners.BaseListener;
import me.ruasus.lrcore.velocity.managers.BaseMessage;
import me.ruasus.lrcore.velocity.managers.BaseYML;

public abstract class BasePlugin implements LRPlugin {
  public final MinecraftChannelIdentifier channel = MinecraftChannelIdentifier.from("ruasus:" + getClass().getPackageName().split("\\.")[2].replaceFirst("^lr", ""));  public ProxyServer proxy;
  public volatile Map<String, CommentedConfigurationNode> configs = Map.of();
  public Logger logger;
  public Path dataDir;
  public String name;

  @Inject
  public BasePlugin(ProxyServer proxy, Logger logger, @DataDirectory Path dataDir, PluginContainer container) {
    this.proxy = proxy;
    this.logger = logger;
    this.dataDir = dataDir;
    this.name = container.getDescription().getName().orElse("Ruasus");
  }

  @Subscribe
  public void onInit(ProxyInitializeEvent event) {
    BaseListener listener = getListener();
    if (hasOutgoing() || listener != null)
      proxy.getChannelRegistrar().register(channel);
    onBat();
    reload();
    BaseMessage.send(this, "server.message.plugin_enabled");
  }

  @Subscribe
  public void onShutdown(ProxyShutdownEvent event) {
    onTat();
    BaseMessage.send(this, "server.message.plugin_disabled");
  }

  public final void reload() {
    BaseYML.reload(this);
    onReload();
    onReloaded();
  }

  public final void send(Player player, Object... args) {
    player.getCurrentServer().ifPresent(s -> send(s, args));
  }

  public final void send(ServerConnection server, Object... args) {
    server.sendPluginMessage(channel, CoreBAOS.from(args));
  }

  public void enableIfPresent(Hook<BasePlugin> hook) {
    if (proxy.getPluginManager().getPlugin(CoreUtils.lower(hook.getId())).isPresent())
      hook.enable();
  }

  public BaseListener getListener() {
    return null;
  }

  public boolean hasOutgoing() {
    return false;
  }
}
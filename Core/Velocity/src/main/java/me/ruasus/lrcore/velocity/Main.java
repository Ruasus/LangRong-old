package me.ruasus.lrcore.velocity;

import java.nio.file.Path;
import java.util.Map;
import java.util.Set;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import me.ruasus.lrcore.common.ApiRegistrationUtil;
import me.ruasus.lrcore.common.LRCoreProvider;
import me.ruasus.lrcore.common.hooks.luckperms._LuckPerms;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.velocity.commands.lrcorevelocity.LRCoreVelocity;
import me.ruasus.lrcore.velocity.hooks.skinsrestorer._SkinsRestorer;
import me.ruasus.lrcore.velocity.listeners.BaseListener;
import me.ruasus.lrcore.velocity.listeners.EventBusListener;
import me.ruasus.lrcore.velocity.listeners.MainListener;
import me.ruasus.lrcore.velocity.listeners.PlaceholderListener;
import me.ruasus.lrcore.velocity.listeners.SyncListener;
import me.ruasus.lrcore.velocity.managers.BaseCache;
import me.ruasus.lrcore.velocity.managers.BaseRDBMS;

public class Main extends BasePlugin {
  private EventBusListener eventBus;
  private PlaceholderListener placeholders;
  private SyncListener sync;

  @Inject
  public Main(ProxyServer proxy, Logger logger, @DataDirectory Path dataDir, PluginContainer container) {
    super(proxy, logger, dataDir, container);
  }

  @Subscribe(priority = Short.MIN_VALUE)
  public void onLateShutdown(ProxyShutdownEvent event) {
    ApiRegistrationUtil.unregister();
    eventBus.close();
    placeholders.close();
    sync.close();
    BaseRDBMS.close();
  }

  @Override
  public void onBat() {
    // Listeners
    eventBus = new EventBusListener(proxy);
    placeholders = new PlaceholderListener(proxy);
    CoreUtils.registerPlaceholder(placeholders, this);
    sync = new SyncListener(this);
    BaseCache.sync = sync;
    sync.register(this, BaseCache.SERVER_META);
    ApiRegistrationUtil.register(new LRCoreProvider(eventBus, placeholders, sync, uuid -> BaseCache.getPlayer(uuid)));
    // Hooks
    enableIfPresent(new _LuckPerms<BasePlugin>(this));
    enableIfPresent(new _SkinsRestorer(this));
    // Commands
    new LRCoreVelocity(this);
  }

  @Override
  public void onReloaded() {
    BaseRDBMS.reload(this);
    BaseCache.reload(this);
  }

  @Override
  public BaseListener getListener() {
    return new MainListener(this);
  }

  @Override
  public Map<String, Set<String>> enums(String file) {
    return file.equals("config.yml") ? Map.of("storage-method", Set.of("MARIADB")) : null;
  }

  @Override
  public String[] extraYML() {
    return new String[]{"config.yml"};
  }
}
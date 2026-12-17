package me.ruasus.lrcore.paper;

import java.util.Map;
import java.util.Set;

import me.ruasus.lrcore.api.events.servers.ServerProxyChangeEvent;
import me.ruasus.lrcore.common.ApiRegistrationUtil;
import me.ruasus.lrcore.common.LRCoreProvider;
import me.ruasus.lrcore.common.events.servers.BaseServerProxyChangeEvent;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.paper.commands.lrcorepaper.LRCorePaper;
import me.ruasus.lrcore.paper.listeners.BaseByteListener;
import me.ruasus.lrcore.paper.listeners.BaseListener;
import me.ruasus.lrcore.paper.listeners.ByteListener;
import me.ruasus.lrcore.paper.listeners.EventBusListener;
import me.ruasus.lrcore.paper.listeners.MainListener;
import me.ruasus.lrcore.paper.listeners.PlaceholderListener;
import me.ruasus.lrcore.paper.listeners.SyncListener;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseRDBMS;

public class Main extends BasePlugin {
  private EventBusListener eventBus;
  private LRCoreProvider core;
  private PlaceholderListener placeholders;
  private SyncListener sync;

  @Override
  public void onBat() {
    // Listeners
    eventBus = new EventBusListener(this);
    placeholders = new PlaceholderListener(this);
    CoreUtils.registerPlaceholder(placeholders, this);
    sync = new SyncListener(this);
    BaseCache.sync = sync;
    sync.register(this, BaseCache.SERVER_META);
    core = new LRCoreProvider(eventBus, placeholders, sync, uuid -> BaseCache.getPlayer(uuid));
    ApiRegistrationUtil.register(core);
    // Commands
    new LRCorePaper(this);
  }

  @Override
  public void onTat() {
    ApiRegistrationUtil.unregister();
    eventBus.close();
    placeholders.close();
    sync.close();
    BaseRDBMS.close();
  }

  @Override
  public void onReload() {
    boolean value = configs.get("config").getBoolean("proxy.enable");
    boolean changed = core.proxy() != value;
    core.proxy(value);
    if (changed)
      eventBus.post(ServerProxyChangeEvent.class, BaseServerProxyChangeEvent::new);
  }

  @Override
  public void onReloaded() {
    BaseCache.reload(this);
    BaseRDBMS.reload(this);
  }

  @Override
  public BaseByteListener getByteListener() {
    return new ByteListener(this);
  }

  @Override
  public BaseListener getListener() {
    return new MainListener(this);
  }

  @Override
  public boolean hasOutgoing() {
    return true;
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
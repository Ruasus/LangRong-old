package me.ruasus.lrdiscord.velocity.hooks.lrcore;

import java.util.Map;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.classes.LRServer;
import me.ruasus.lrcore.api.events.servers.LRServerMetaChangedEvent;
import me.ruasus.lrcore.api.events.servers.LRServersLoadedEvent;
import me.ruasus.lrcore.common.hooks.Hook;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrdiscord.api.classes.DiscordServerData;
import me.ruasus.lrdiscord.velocity.managers.ManagerRDBMS;

public class _LRCore extends Hook<BasePlugin> {
  public _LRCore(BasePlugin plugin) {
    super(plugin);
  }

  @Override
  public String getId() {
    return "lrcore";
  }

  @Override
  public void enable() {
    LRProvider.get().getEventBus().subscribe(plugin, LRServersLoadedEvent.class, this::onLRServersLoaded);
    LRProvider.get().getEventBus().subscribe(plugin, LRServerMetaChangedEvent.class, this::onLRServerMetaChanged);
  }

  private void onLRServersLoaded(LRServersLoadedEvent event) {
    Map<String, DiscordServerData> rows = ManagerRDBMS.getServers();
    for (LRServer<?> server : event.getServers()) {
      server.extra(DiscordServerData.class, () -> rows.getOrDefault(server.getId(), new DiscordServerData()));
    }
  }

  private void onLRServerMetaChanged(LRServerMetaChangedEvent event) {
    DiscordServerData row = ManagerRDBMS.getServer(event.getServer().getId());
    DiscordServerData data = event.getServer().extra(DiscordServerData.class, DiscordServerData::new);
    data.chatWebhook = row != null ? row.chatWebhook : null;
    data.consoleWebhook = row != null ? row.consoleWebhook : null;
  }
}
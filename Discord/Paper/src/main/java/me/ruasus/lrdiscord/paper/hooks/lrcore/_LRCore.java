package me.ruasus.lrdiscord.paper.hooks.lrcore;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.events.servers.LRServerMetaChangedEvent;
import me.ruasus.lrcore.common.hooks.Hook;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrdiscord.paper.managers.ManagerRDBMS;

public class _LRCore extends Hook<BasePlugin> {
  public _LRCore(BasePlugin plugin) {
    super(plugin);
  }

  @Override
  public String getId() {
    return "LRCore";
  }

  @Override
  public void enable() {
    LRProvider.get().getEventBus().subscribe(plugin, LRServerMetaChangedEvent.class, this::onLRServerMetaChanged);
  }

  private void onLRServerMetaChanged(LRServerMetaChangedEvent event) {
    ManagerRDBMS.loadServer();
  }
}
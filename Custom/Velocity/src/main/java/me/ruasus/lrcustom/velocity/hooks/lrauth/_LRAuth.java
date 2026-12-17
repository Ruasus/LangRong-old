package me.ruasus.lrcustom.velocity.hooks.lrauth;

import me.ruasus.lrauth.api.events.players.LRPlayerAuthChangedEvent;
import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.hooks.Hook;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcustom.velocity.managers.UtilsManager;

public class _LRAuth extends Hook<BasePlugin> {
  public _LRAuth(BasePlugin plugin) {
    super(plugin);
  }

  @Override
  public String getId() {
    return "lrauth";
  }

  @Override
  public void enable() {
    LRProvider.get().getEventBus().subscribe(plugin, LRPlayerAuthChangedEvent.class, this::onLRPlayerAuthChanged);
  }

  private void onLRPlayerAuthChanged(LRPlayerAuthChangedEvent event) {
    BasePlayer lp = (BasePlayer) event.getPlayer();
    if (lp.authed())
      UtilsManager.announceJoin(plugin, lp);
  }
}
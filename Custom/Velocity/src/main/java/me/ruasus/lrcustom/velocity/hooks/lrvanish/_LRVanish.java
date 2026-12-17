package me.ruasus.lrcustom.velocity.hooks.lrvanish;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.hooks.Hook;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcustom.velocity.managers.UtilsManager;
import me.ruasus.lrvanish.api.events.players.LRPlayerVanishChangedEvent;

public class _LRVanish extends Hook<BasePlugin> {
  public _LRVanish(BasePlugin plugin) {
    super(plugin);
  }

  @Override
  public String getId() {
    return "lrvanish";
  }

  @Override
  public void enable() {
    LRProvider.get().getEventBus().subscribe(plugin, LRPlayerVanishChangedEvent.class, this::onLRPlayerVanishChanged);
  }

  private void onLRPlayerVanishChanged(LRPlayerVanishChangedEvent event) {
    BasePlayer lp = (BasePlayer) event.getPlayer();
    if (!event.broadcast() || !lp.authed())
      return;
    if (lp.vanished() == Boolean.TRUE)
      UtilsManager.announceQuit(plugin, lp.getSession(), false);
    else
      UtilsManager.announceJoin(plugin, lp);
  }
}
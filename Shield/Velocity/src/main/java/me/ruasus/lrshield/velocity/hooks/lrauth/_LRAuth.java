package me.ruasus.lrshield.velocity.hooks.lrauth;

import me.ruasus.lrauth.api.events.players.LRPlayerAuthChangedEvent;
import me.ruasus.lrauth.api.managers.Utils;
import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.hooks.Hook;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrshield.common.api.enums.ShieldPacket;
import me.ruasus.lrshield.velocity.managers.CacheManager;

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
    CacheManager.authCommand = cmd -> Utils.getCommands().contains(CoreUtils.lower(cmd.split(" ", 2)[0]));
    LRProvider.get().getEventBus().subscribe(plugin, LRPlayerAuthChangedEvent.class, this::onLRPlayerAuthChangedEvent);
  }

  private void onLRPlayerAuthChangedEvent(LRPlayerAuthChangedEvent event) {
    plugin.send(((BasePlayer) event.getPlayer()).getSession(), ShieldPacket.UPDATE);
  }
}
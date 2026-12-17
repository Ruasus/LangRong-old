package me.ruasus.lrcore.common.hooks.luckperms;

import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.events.players.LRPlayerGetPrefixEvent;
import me.ruasus.lrcore.api.events.players.LRPlayerGetSuffixEvent;
import me.ruasus.lrcore.common.hooks.Hook;

public class _LuckPerms<P> extends Hook<P> {
  public _LuckPerms(P plugin) {
    super(plugin);
  }

  @Override
  public String getId() {
    return "LuckPerms";
  }

  @Override
  public void enable() {
    LRProvider.get().getEventBus().subscribe(plugin, LRPlayerGetPrefixEvent.class, this::onLRPlayerGetPrefix);
    LRProvider.get().getEventBus().subscribe(plugin, LRPlayerGetSuffixEvent.class, this::onLRPlayerGetSuffixEvent);
  }

  private void onLRPlayerGetPrefix(LRPlayerGetPrefixEvent event) {
    User user = LuckPermsProvider.get().getUserManager().getUser(event.getPlayer().getUUID());
    if (user == null)
      return;
    String value = user.getCachedData().getMetaData().getPrefix();
    if (value != null)
      event.value(value);
  }

  private void onLRPlayerGetSuffixEvent(LRPlayerGetSuffixEvent event) {
    User user = LuckPermsProvider.get().getUserManager().getUser(event.getPlayer().getUUID());
    if (user == null)
      return;
    String value = user.getCachedData().getMetaData().getSuffix();
    if (value != null)
      event.value(value);
  }
}
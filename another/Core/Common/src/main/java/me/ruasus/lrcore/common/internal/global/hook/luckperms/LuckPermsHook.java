package me.ruasus.lrcore.common.internal.global.hook.luckperms;

import net.luckperms.api.LuckPermsProvider;
import net.luckperms.api.model.user.User;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.event.EventBus;
import me.ruasus.lrcore.api.event.player.LRPlayerGetPrefixEvent;
import me.ruasus.lrcore.api.event.player.LRPlayerGetSuffixEvent;
import me.ruasus.lrcore.common.external.hook.Hook;

public class LuckPermsHook<P> extends Hook<P> {
  public LuckPermsHook(P plugin) {
    super(plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getId() {
    return "LuckPerms";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void enable() {
    EventBus bus = LRProvider.get().getEventBus();
    bus.subscribe(plugin, LRPlayerGetPrefixEvent.class, this::onLRPlayerGetPrefix);
    bus.subscribe(plugin, LRPlayerGetSuffixEvent.class, this::onLRPlayerGetSuffixEvent);
  }

  private void onLRPlayerGetPrefix(LRPlayerGetPrefixEvent event) {
    if (event.isChanged())
      return;
    User user = LuckPermsProvider.get().getUserManager().getUser(event.getPlayer().getUUID());
    if (user == null)
      return;
    String value = user.getCachedData().getMetaData().getPrefix();
    if (value != null)
      event.value(value);
  }

  private void onLRPlayerGetSuffixEvent(LRPlayerGetSuffixEvent event) {
    if (event.isChanged())
      return;
    User user = LuckPermsProvider.get().getUserManager().getUser(event.getPlayer().getUUID());
    if (user == null)
      return;
    String value = user.getCachedData().getMetaData().getSuffix();
    if (value != null)
      event.value(value);
  }
}
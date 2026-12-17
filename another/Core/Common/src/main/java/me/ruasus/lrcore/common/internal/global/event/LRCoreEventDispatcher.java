package me.ruasus.lrcore.common.internal.global.event;

import java.util.List;

import me.ruasus.lrcore.api.event.player.LRPlayerGetPrefixEvent;
import me.ruasus.lrcore.api.event.player.LRPlayerGetSuffixEvent;
import me.ruasus.lrcore.api.event.player.LRPlayerQuitEvent;
import me.ruasus.lrcore.api.event.server.LRServerMetaChangedEvent;
import me.ruasus.lrcore.api.event.server.LRServersLoadedEvent;
import me.ruasus.lrcore.api.model.LRPlayer;
import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.event.AbsEventBus;
import me.ruasus.lrcore.common.external.event.EventDispatcher;
import me.ruasus.lrcore.common.internal.global.event.player.ImplLRPlayerGetPrefixEvent;
import me.ruasus.lrcore.common.internal.global.event.player.ImplLRPlayerGetSuffixEvent;
import me.ruasus.lrcore.common.internal.global.event.player.ImplLRPlayerQuitEvent;
import me.ruasus.lrcore.common.internal.global.event.server.ImplLRServerMetaChangedEvent;
import me.ruasus.lrcore.common.internal.global.event.server.ImplLRServersLoadedEvent;

public final class LRCoreEventDispatcher extends EventDispatcher {
  public LRCoreEventDispatcher(final AbsEventBus<?, ?> eventBus) {
    super(eventBus);
  }

  public String dispatchPlayerGetPrefix(final LRPlayer player) {
    if (!getEventBus().shouldPost(LRPlayerGetPrefixEvent.class))
      return "";
    ImplLRPlayerGetPrefixEvent event = new ImplLRPlayerGetPrefixEvent(player);
    getEventBus().post(event);
    return event.value();
  }

  public String dispatchPlayerGetSuffix(final LRPlayer player) {
    if (!getEventBus().shouldPost(LRPlayerGetSuffixEvent.class))
      return "";
    ImplLRPlayerGetSuffixEvent event = new ImplLRPlayerGetSuffixEvent(player);
    getEventBus().post(event);
    return event.value();
  }

  public void dispatchPlayerQuit(final LRPlayer player) {
    if (getEventBus().shouldPost(LRPlayerQuitEvent.class))
      getEventBus().post(new ImplLRPlayerQuitEvent(player));
  }

  public void dispatchServerMetaChanged(final LRServer server) {
    if (getEventBus().shouldPost(LRServerMetaChangedEvent.class))
      getEventBus().post(new ImplLRServerMetaChangedEvent(server));
  }

  public void dispatchServersLoaded(final List<? extends LRServer> servers) {
    if (getEventBus().shouldPost(LRServersLoadedEvent.class))
      getEventBus().post(new ImplLRServersLoadedEvent(servers));
  }
}
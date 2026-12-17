package me.ruasus.lrcore.common;

import java.util.UUID;
import java.util.function.Function;

import me.ruasus.lrcore.api.LRCore;
import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.common.events.AbstractEventBus;
import me.ruasus.lrcore.common.placeholders.AbstractPlaceholderRegistry;
import me.ruasus.lrcore.common.sync.AbstractSyncRegistry;

public class LRCoreProvider implements LRCore {
  private final AbstractEventBus<?> eventBus;
  private final Function<UUID, LRPlayer> players;
  private final AbstractPlaceholderRegistry<?> placeholders;
  private final AbstractSyncRegistry<?> sync;
  private volatile boolean authRequested;
  private volatile boolean proxy;

  public LRCoreProvider(AbstractEventBus<?> eventBus, AbstractPlaceholderRegistry<?> placeholders, AbstractSyncRegistry<?> sync, Function<UUID, LRPlayer> players) {
    this.eventBus = eventBus;
    this.placeholders = placeholders;
    this.sync = sync;
    this.players = players;
  }

  @Override
  public AbstractEventBus<?> getEventBus() {
    return eventBus;
  }

  @Override
  public AbstractPlaceholderRegistry<?> getPlaceholders() {
    return placeholders;
  }

  @Override
  public boolean authRequested() {
    return authRequested;
  }

  @Override
  public boolean proxy() {
    return proxy;
  }

  @Override
  public LRPlayer getPlayer(UUID uuid) {
    return players.apply(uuid);
  }

  public AbstractSyncRegistry<?> getSync() {
    return sync;
  }

  public void authRequested(boolean value) {
    this.authRequested = value;
  }

  public void proxy(boolean value) {
    this.proxy = value;
  }
}
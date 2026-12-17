package me.ruasus.lrcore.api;

import java.util.UUID;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.api.events.EventBus;
import me.ruasus.lrcore.api.placeholders.PlaceholderRegistry;

public interface LRCore {
  boolean authRequested();

  boolean proxy();

  EventBus getEventBus();

  LRPlayer getPlayer(UUID uuid);

  PlaceholderRegistry getPlaceholders();
}
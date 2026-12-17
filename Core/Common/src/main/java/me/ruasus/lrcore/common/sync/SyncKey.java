package me.ruasus.lrcore.common.sync;

import java.util.function.Consumer;

import me.ruasus.lrcore.api.classes.LRPlayer;

public sealed interface SyncKey {
  String id();

  record Player(String id, Consumer<LRPlayer> loader) implements SyncKey {}

  record Server(String id, Consumer<String> loader) implements SyncKey {}
}
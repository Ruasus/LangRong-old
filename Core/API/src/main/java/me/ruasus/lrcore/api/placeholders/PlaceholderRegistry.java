package me.ruasus.lrcore.api.placeholders;

import me.ruasus.lrcore.api.classes.LRPlayer;

public interface PlaceholderRegistry {
  String resolve(String id, LRPlayer player, String params);
}
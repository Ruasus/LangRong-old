package me.ruasus.lrcore.api.placeholders;

import me.ruasus.lrcore.api.classes.LRPlayer;

@FunctionalInterface
public interface PlaceholderResolver {
  String resolve(LRPlayer player, String params);
}
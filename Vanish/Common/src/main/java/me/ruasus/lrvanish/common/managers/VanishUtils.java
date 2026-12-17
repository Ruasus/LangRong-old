package me.ruasus.lrvanish.common.managers;

import me.ruasus.lrcore.common.apis.LRPlugin;
import me.ruasus.lrcore.common.managers.CoreUtils;

public class VanishUtils {
  public static void registerPlaceholder(final LRPlugin plugin) {
    CoreUtils.placeholder(plugin, "player_vanished", (player, params) -> player != null ? String.valueOf(player.vanished() == Boolean.TRUE) : null);
  }
}
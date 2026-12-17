package me.ruasus.lrauth.common.managers;

import me.ruasus.lrcore.common.apis.LRPlugin;
import me.ruasus.lrcore.common.managers.CoreUtils;

public class AuthUtils {
  public static void registerPlaceholder(final LRPlugin plugin) {
    CoreUtils.placeholder(plugin, "player_authed", (player, params) -> player != null ? String.valueOf(player.authed()) : null);
  }
}
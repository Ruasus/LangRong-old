package me.ruasus.lrdiscord.api;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrdiscord.api.classes.DiscordPlayerData;

public final class LRDiscord {
  private LRDiscord() {}

  public static Long getDiscordId(LRPlayer player) {
    if (player == null)
      return null;
    DiscordPlayerData data = player.extra(DiscordPlayerData.class);
    return data != null ? data.getDiscordId() : null;
  }
}
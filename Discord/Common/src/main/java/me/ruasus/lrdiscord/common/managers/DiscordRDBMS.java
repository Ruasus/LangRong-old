package me.ruasus.lrdiscord.common.managers;

import java.util.UUID;

import me.ruasus.lrcore.common.managers.CoreRDBMS;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrdiscord.common.utils.DiscordUtils;

public class DiscordRDBMS {
  public static Long getDiscordId(UUID uuid) {
    return CoreRDBMS.query("SELECT `discord_id` FROM `lr_players` WHERE `uuid_most` = ? AND `uuid_least` = ?", rs -> {
      if (!rs.next())
        return null;
      long id = rs.getLong("discord_id");
      return rs.wasNull() ? null : id;
    }, uuid);
  }

  public static boolean setDiscordId(UUID uuid, Long discordId) {
    boolean updated = CoreRDBMS.update("UPDATE `lr_players` SET `discord_id` = ? WHERE `uuid_most` = ? AND `uuid_least` = ?", discordId, uuid) > 0;
    if (updated)
      CoreUtils.core().getSync().invalidate(DiscordUtils.PLAYER_DISCORD_ID, uuid);
    return updated;
  }
}
package me.ruasus.lrdiscord.common.utils;

import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import me.ruasus.lrcore.common.LRCoreProvider;
import me.ruasus.lrcore.common.apis.LRPlugin;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.common.sync.SyncKey;
import me.ruasus.lrdiscord.api.classes.DiscordPlayerData;
import me.ruasus.lrdiscord.common.managers.DiscordRDBMS;

public final class DiscordUtils {
  public static final String WEBHOOK_PREFIX = "https://discord.com/api/webhooks/";
  private static final Pattern WEBHOOK = Pattern.compile("(?:" + Pattern.quote(WEBHOOK_PREFIX) + ")?(\\d+/[\\w-]+)");
  public static final SyncKey.Player PLAYER_DISCORD_ID = new SyncKey.Player(
    "lrdiscord:discord_id",
    player -> player.extra(DiscordPlayerData.class, DiscordPlayerData::new).setDiscordId(DiscordRDBMS.getDiscordId(player.getUUID()))
  );

  private DiscordUtils() {}

  public static String parseWebhook(String input) {
    Matcher matcher = WEBHOOK.matcher(input);
    return matcher.matches() ? matcher.group(1) : null;
  }

public static void register(final LRPlugin plugin) {
    LRCoreProvider core = CoreUtils.core();
    core.getSync().register(plugin, PLAYER_DISCORD_ID);
    CoreUtils.placeholder(plugin, "lr_player_discord_id", (player, params) -> {
      if (player == null)
        return null;
      DiscordPlayerData data = player.extra(DiscordPlayerData.class);
      return data != null ? Objects.toString(data.getDiscordId(), null) : null;
    });
  }
}
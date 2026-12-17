package me.ruasus.lrdiscord.paper.managers;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import me.ruasus.lrcore.common.managers.CoreRDBMS;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrdiscord.api.classes.DiscordServerData;

public class ManagerRDBMS {
  public static boolean setChatWebhook(String webhook) {
    return CoreRDBMS.update("UPDATE `lr_servers` SET `chat_webhook` = ? WHERE `id` = ?", webhook, BaseCache.server.getId()) > 0;
  }

  public static boolean setConsoleWebhook(String webhook) {
    return CoreRDBMS.update("UPDATE `lr_servers` SET `console_webhook` = ? WHERE `id` = ?", webhook, BaseCache.server.getId()) > 0;
  }

  public static void loadServer() {
    CoreRDBMS.query("SELECT `chat_webhook`, `console_webhook` FROM `lr_servers` WHERE `id` = ?", rs -> {
      DiscordServerData data = BaseCache.server.extra(DiscordServerData.class, DiscordServerData::new);
      boolean found = rs.next();
      data.chatWebhook = found ? rs.getString("chat_webhook") : null;
      data.consoleWebhook = found ? rs.getString("console_webhook") : null;
      return null;
    }, BaseCache.server.getId());
  }

  public static void reload() {
    Map<String, String> cols = new LinkedHashMap<>();
    cols.put("uuid_most", "BIGINT NOT NULL");
    cols.put("uuid_least", "BIGINT NOT NULL");
    cols.put("discord_id", "BIGINT DEFAULT NULL");
    CoreRDBMS.table("lr_players", cols, new HashSet<>(Arrays.asList("uuid_most", "uuid_least")));
    Map<String, String> cols1 = new LinkedHashMap<>();
    cols1.put("id", "VARCHAR(255) NOT NULL");
    cols1.put("chat_webhook", "TEXT");
    cols1.put("console_webhook", "TEXT");
    CoreRDBMS.table("lr_servers", cols1, Set.of("id"));
  }
}
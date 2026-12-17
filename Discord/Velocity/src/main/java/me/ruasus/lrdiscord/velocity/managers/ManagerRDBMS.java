package me.ruasus.lrdiscord.velocity.managers;

import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import me.ruasus.lrcore.common.managers.CoreRDBMS;
import me.ruasus.lrdiscord.api.classes.DiscordServerData;

public class ManagerRDBMS {
  public static boolean setChatWebhook(String id, String webhook) {
    return CoreRDBMS.update("UPDATE `lr_servers` SET `chat_webhook` = ? WHERE `id` = ?", webhook, id) > 0;
  }

  public static boolean setConsoleWebhook(String id, String webhook) {
    return CoreRDBMS.update("UPDATE `lr_servers` SET `console_webhook` = ? WHERE `id` = ?", webhook, id) > 0;
  }

  public static DiscordServerData getServer(String id) {
    return CoreRDBMS.query("SELECT `chat_webhook`, `console_webhook` FROM `lr_servers` WHERE `id` = ?", rs -> {
      if (!rs.next())
        return null;
      DiscordServerData data = new DiscordServerData();
      data.chatWebhook = rs.getString("chat_webhook");
      data.consoleWebhook = rs.getString("console_webhook");
      return data;
    }, id);
  }

  public static Map<String, DiscordServerData> getServers() {
    return CoreRDBMS.query("SELECT `id`, `chat_webhook`, `console_webhook` FROM `lr_servers`", rs -> {
      Map<String, DiscordServerData> map = new HashMap<>();
      while (rs.next()) {
        DiscordServerData data = new DiscordServerData();
        data.chatWebhook = rs.getString("chat_webhook");
        data.consoleWebhook = rs.getString("console_webhook");
        map.put(rs.getString("id"), data);
      }
      return map;
    });
  }

  public static void reload() {
    Map<String, String> cols = new LinkedHashMap<>();
    cols.put("uuid_most", "BIGINT NOT NULL");
    cols.put("uuid_least", "BIGINT NOT NULL");
    cols.put("discord_id", "BIGINT DEFAULT NULL");
    CoreRDBMS.table("lr_players", cols, new HashSet<>(Arrays.asList("uuid_most", "uuid_least")));
    Map<String, String> serverCols = new LinkedHashMap<>();
    serverCols.put("id", "VARCHAR(255) NOT NULL");
    serverCols.put("chat_webhook", "TEXT");
    serverCols.put("console_webhook", "TEXT");
    CoreRDBMS.table("lr_servers", serverCols, Set.of("id"));
  }
}
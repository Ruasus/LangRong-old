package me.ruasus.lrauth.paper.managers;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import me.ruasus.lrcore.common.managers.CoreRDBMS;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.managers.BaseYML;

public class RDBMSManager {
  public static void changePassword(UUID uuid, String newPassword) {
    CoreRDBMS.update("UPDATE `lr_players` SET `password` = ? WHERE `uuid_most` = ? AND `uuid_least` = ?",  newPassword, uuid);
  }

  public static String getPassword(UUID uuid) {
    return CoreRDBMS.query("SELECT `password` FROM `lr_players` WHERE `uuid_most` = ? AND `uuid_least` = ?",
      rs -> rs.next() ? rs.getString("password") : null,
      uuid
    );
  }

  public static boolean register(UUID uuid, String password) {
    if (CoreRDBMS.update("UPDATE `lr_players` SET `password` = ? WHERE `uuid_most` = ? AND `uuid_least` = ? AND `password` IS NULL", password, uuid) > 0)
      return true;
    return CoreRDBMS.update("INSERT IGNORE INTO `lr_players` (`uuid_most`, `uuid_least`, `password`) VALUES (?, ?, ?)", uuid, password) > 0;
  }

  public static void unregister(UUID uuid) {
    CoreRDBMS.update("UPDATE `lr_players` SET `password` = NULL WHERE `uuid_most` = ? AND `uuid_least` = ?", uuid);
  }

  public static boolean reload(BasePlugin plugin) {
    Map<String, String> cols = new LinkedHashMap<>();
    cols.put("uuid_most", "BIGINT NOT NULL");
    cols.put("uuid_least", "BIGINT NOT NULL");
    cols.put("password", "VARCHAR(255) DEFAULT NULL");
    CoreRDBMS.table("lr_players", cols, new HashSet<>(Arrays.asList("uuid_most", "uuid_least")));
    Map<String, String> cols1 = new LinkedHashMap<>();
    cols1.put("hash", "VARCHAR(255) NOT NULL");
    CoreRDBMS.table("auth_hash", cols1, new HashSet<>(Arrays.asList("hash")));
    String hash = BaseYML.getString(plugin, "config", "hash");
    String sHash = CoreRDBMS.query("SELECT `hash` FROM `auth_hash`",
      rs -> rs.next() ? rs.getString("hash") : null
    );
    boolean changed = sHash != null && !sHash.equalsIgnoreCase(hash);
    if (changed)
      CoreRDBMS.update("UPDATE `lr_players` SET `password` = NULL");
    if (!hash.equalsIgnoreCase(sHash)) {
      CoreRDBMS.update("DELETE FROM `auth_hash`");
      CoreRDBMS.update("INSERT INTO `auth_hash` (`hash`) VALUES (?)", hash);
    }
    return changed;
  }
}
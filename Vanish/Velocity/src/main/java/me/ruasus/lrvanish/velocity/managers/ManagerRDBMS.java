package me.ruasus.lrvanish.velocity.managers;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

import me.ruasus.lrcore.common.managers.CoreRDBMS;

public class ManagerRDBMS {
  public static boolean vanished(UUID uuid) {
    return CoreRDBMS.query(
      "SELECT `vanish` FROM `lr_players` WHERE `uuid_most` = ? AND `uuid_least` = ?",
      rs -> rs.next() ? rs.getBoolean("vanish") : false,
      uuid
    );
  }

  public static void vanish(UUID uuid, boolean toggle) {
    CoreRDBMS.update("INSERT INTO `lr_players` (`uuid_most`, `uuid_least`, `vanish`) VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE `vanish` = ?", uuid.getMostSignificantBits(), uuid.getLeastSignificantBits(), toggle, toggle);
  }

  public static void reload() {
    Map<String, String> cols = new LinkedHashMap<>();
    cols.put("uuid_most", "BIGINT NOT NULL");
    cols.put("uuid_least", "BIGINT NOT NULL");
    cols.put("vanish", "BOOLEAN DEFAULT FALSE");
    CoreRDBMS.table("lr_players", cols, new HashSet<>(Arrays.asList("uuid_most", "uuid_least")));
  }
}
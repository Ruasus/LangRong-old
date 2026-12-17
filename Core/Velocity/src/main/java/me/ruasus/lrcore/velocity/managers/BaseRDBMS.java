package me.ruasus.lrcore.velocity.managers;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

import me.ruasus.lrcore.common.apis.enums.CorePacket;
import me.ruasus.lrcore.common.managers.CoreBAIS;
import me.ruasus.lrcore.common.managers.CoreMessenger;
import me.ruasus.lrcore.common.managers.CoreRDBMS;
import me.ruasus.lrcore.velocity.BasePlugin;

public class BaseRDBMS {
  public record Server(String display, int maxPlayers) {}

  public static boolean setDisplay(String id, String display) {
    return CoreRDBMS.update("UPDATE `lr_servers` SET `display` = ? WHERE `id` = ?", display, id) > 0;
  }

  public static Map<String, Server> getServers() {
    return CoreRDBMS.query("SELECT `id`, `display`, `max_players` FROM `lr_servers`", rs -> {
      Map<String, Server> map = new HashMap<>();
      while (rs.next())
        map.put(rs.getString("id"), new Server(rs.getString("display"), rs.getInt("max_players")));
      return map;
    });
  }

  public static Server getServer(String id) {
    return CoreRDBMS.query("SELECT `display`, `max_players` FROM `lr_servers` WHERE `id` = ?", rs -> rs.next() ? new Server(rs.getString("display"), rs.getInt("max_players")) : null, id);
  }

  public static void close() {
    CoreMessenger.close();
    CoreRDBMS.close();
  }

  public static void reload(BasePlugin plugin) {
    CoreRDBMS.reload(new CoreRDBMS.Config(
      BaseYML.getString(plugin, "config", "data.host"),
      BaseYML.getInt(plugin, "config", "data.port"),
      BaseYML.getString(plugin, "config", "data.ssl_mode"),
      BaseYML.getString(plugin, "config", "data.database"),
      BaseYML.getString(plugin, "config", "data.username"),
      BaseYML.getString(plugin, "config", "data.password"),
      BaseYML.getInt(plugin, "config", "data.pool.maximum_pool_size"),
      BaseYML.getInt(plugin, "config", "data.pool.minimum_idle"),
      BaseYML.getLong(plugin, "config", "data.pool.connection_timeout"),
      BaseYML.getLong(plugin, "config", "data.pool.idle_timeout"),
      BaseYML.getLong(plugin, "config", "data.pool.max_lifetime")
    ));
    boolean messaging = BaseYML.getBoolean(plugin, "config", "messaging_service.sql.enable");
    CoreRDBMS.CreateMessages(messaging);
    CoreRDBMS.CreateServers();
    CoreMessenger.reload(
      new CoreMessenger.Config(
        messaging,
        BaseYML.getInt(plugin, "config", "messaging_service.sql.polling_interval"),
        BaseYML.getInt(plugin, "config", "messaging_service.sql.cleaning_interval")
      ),
      (channel, data) -> {
        if (!channel.equals(plugin.channel.getId()))
          return;
        try (CoreBAIS in = new CoreBAIS(Base64.getDecoder().decode(data))) {
          if (in.readEnum(CorePacket.class) == CorePacket.SYNC)
            BaseCache.sync.receive(in);
        } catch (IOException e) {
          throw new UncheckedIOException(e);
        }
      }
    );
  }
}
package me.ruasus.lrcore.paper.managers;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Collection;
import java.util.Map;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import me.ruasus.lrcore.api.events.servers.LRServerMetaChangedEvent;
import me.ruasus.lrcore.common.events.servers.BaseLRServerMetaChangedEvent;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.common.sync.AbstractSyncRegistry;
import me.ruasus.lrcore.common.sync.SyncKey;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.classes.BaseServer;

public class BaseCache {
  private static final Map<UUID, BasePlayer> playerMap = new ConcurrentHashMap<>();
  public static final BaseServer server = new BaseServer("ruasus");
  public static final SyncKey.Server SERVER_META = new SyncKey.Server("lr:server_meta", id -> {
    if (id.equals(server.getId()))
      refreshServer();
  });
  public static volatile AbstractSyncRegistry<?> sync;

  public static Collection<BasePlayer> players() {
    return playerMap.values();
  }

  public static BasePlayer getPlayer(Player player) {
    return getPlayer(player.getUniqueId());
  }

  public static BasePlayer getPlayer(UUID uuid) {
    return playerMap.get(uuid);
  }

  public static void putPlayer(Player player) {
    BasePlayer lp = new BasePlayer(player);
    playerMap.put(player.getUniqueId(), lp);
    sync.load(lp);
  }

  public static void removePlayer(Player player) {
    playerMap.remove(player.getUniqueId());
  }

  public static void refreshServer() {
    BaseRDBMS.Server row = BaseRDBMS.getServer(server.getId());
    server.setDisplay(row != null ? row.display() : null);
    CoreUtils.post(LRServerMetaChangedEvent.class, () -> new BaseLRServerMetaChangedEvent(server));
  }

  public static void updateServer(String id) {
    sync.invalidate(SERVER_META, id);
  }

  public static void reload(BasePlugin plugin) {
    server.setId(BaseYML.getString(plugin, "config", "id"));
    server.setMaxPlayers(Bukkit.getMaxPlayers());
  }
}
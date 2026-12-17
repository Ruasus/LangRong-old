package me.ruasus.lrcore.velocity.managers;

import java.util.concurrent.ConcurrentHashMap;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.ServerConnection;
import com.velocitypowered.api.proxy.server.RegisteredServer;

import me.ruasus.lrcore.api.events.servers.LRServerMetaChangedEvent;
import me.ruasus.lrcore.api.events.servers.LRServersLoadedEvent;
import me.ruasus.lrcore.common.events.servers.BaseLRServerMetaChangedEvent;
import me.ruasus.lrcore.common.events.servers.BaseLRServersLoadedEvent;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.common.sync.AbstractSyncRegistry;
import me.ruasus.lrcore.common.sync.SyncKey;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcore.velocity.classes.BaseServer;

public class BaseCache {
  private static final Map<UUID, BasePlayer> playerMap = new ConcurrentHashMap<>();
  private static final Object rowsLock = new Object();
  private static volatile Map<RegisteredServer, BaseServer> serverMap = new ConcurrentHashMap<>();
  private static volatile Map<String, BaseRDBMS.Server> rows = Map.of();
  public static final SyncKey.Server SERVER_META = new SyncKey.Server("lr:server_meta", BaseCache::refreshServer);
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

  public static Set<String> serverIds() {
    return rows.keySet();
  }

  public static void putPlayer(Player player) {
    BasePlayer lp = new BasePlayer(player);
    playerMap.put(player.getUniqueId(), lp);
    sync.load(lp);
  }

  public static void removePlayer(Player player) {
    BasePlayer lp = playerMap.remove(player.getUniqueId());
    if (lp != null)
      lp.setNewServer(null);
  }

  public static void refreshServer(String id) {
    BaseRDBMS.Server row = BaseRDBMS.getServer(id);
    synchronized (rowsLock) {
      Map<String, BaseRDBMS.Server> next = new HashMap<>(rows);
      if (row != null)
        next.put(id, row);
      else
        next.remove(id);
      rows = next;
    }
    for (BaseServer server : serverMap.values()) {
      if (!server.getId().equals(id))
        continue;
      server.setDisplay(row != null ? row.display() : null);
      server.setMaxPlayers(row != null ? row.maxPlayers() : 0);
      CoreUtils.post(LRServerMetaChangedEvent.class, () -> new BaseLRServerMetaChangedEvent(server));
    }
  }

  public static void updateServer(ServerPostConnectEvent event) {
    Player player = event.getPlayer();
    BasePlayer lp = getPlayer(player);
    if (lp == null)
      return;
    lp.setOldServer(getServer(event.getPreviousServer()));
    lp.setNewServer(getServer(player.getCurrentServer().map(ServerConnection::getServer).orElse(null)));
  }

  public static void updateServer(String id) {
    sync.invalidate(SERVER_META, id);
  }

  public static void reload(BasePlugin plugin) {
    serverMap = buildServers(plugin);
  }

  private static Map<RegisteredServer, BaseServer> buildServers(BasePlugin plugin) {
    rows = BaseRDBMS.getServers();
    Map<RegisteredServer, BaseServer> map = new ConcurrentHashMap<>();
    plugin.proxy.getAllServers().forEach(reg -> {
      BaseServer server = newServer(reg);
      for (Player player : reg.getPlayersConnected()) {
        BasePlayer lp = BaseCache.getPlayer(player);
        if (lp != null)
          lp.setNewServer(server);
      }
      map.put(reg, server);
    });
    CoreUtils.post(LRServersLoadedEvent.class, () -> new BaseLRServersLoadedEvent(List.copyOf(map.values())));
    return map;
  }

  private static BaseServer getServer(RegisteredServer server) {
    if (server == null)
      return null;
    return serverMap.computeIfAbsent(server, BaseCache::newServer);
  }

  private static BaseServer newServer(RegisteredServer reg) {
    BaseServer server = new BaseServer(reg);
    BaseRDBMS.Server row = rows.get(server.getId());
    if (row != null) {
      if (row.display() != null)
        server.setDisplay(row.display());
      server.setMaxPlayers(row.maxPlayers());
    }
    return server;
  }
}
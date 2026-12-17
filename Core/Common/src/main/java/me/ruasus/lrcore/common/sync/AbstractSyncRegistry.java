package me.ruasus.lrcore.common.sync;

import java.io.IOException;
import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.function.Function;
import java.util.function.Supplier;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.common.apis.LRPlugin;
import me.ruasus.lrcore.common.apis.enums.CorePacket;
import me.ruasus.lrcore.common.apis.enums.SyncScope;
import me.ruasus.lrcore.common.managers.CoreBAIS;
import me.ruasus.lrcore.common.managers.CoreMessenger;
import me.ruasus.lrcore.common.managers.CoreUtils;

public abstract class AbstractSyncRegistry<P> implements AutoCloseable {
  private record Entry<P>(P plugin, SyncKey key) {}

  private static final System.Logger logger = System.getLogger(AbstractSyncRegistry.class.getName());
  private final Map<String, Entry<P>> entries = new ConcurrentHashMap<>();
  private final ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
  private final Function<UUID, ? extends LRPlayer> players;
  private final Supplier<? extends Collection<? extends LRPlayer>> online;
  private final String channel;

  protected AbstractSyncRegistry(String channel, Function<UUID, ? extends LRPlayer> players, Supplier<? extends Collection<? extends LRPlayer>> online) {
    this.channel = channel;
    this.players = players;
    this.online = online;
  }

  public void register(LRPlugin plugin, SyncKey key) {
    Objects.requireNonNull(plugin, "plugin");
    Objects.requireNonNull(key, "key");
    String id = CoreUtils.lower(key.id());
    if (id.indexOf(':') <= 0)
      throw new IllegalArgumentException("Sync key id needs namespace: " + key.id());
    if (entries.putIfAbsent(id, new Entry<>(checkPlugin(plugin), key)) != null)
      throw new IllegalStateException("Sync key already registered: " + key.id());
    if (key instanceof SyncKey.Player playerKey)
      online.get().forEach(player -> load(playerKey, player));
  }

  public void invalidate(SyncKey.Player key, UUID uuid) {
    String id = CoreUtils.lower(key.id());
    LRPlayer player = players.apply(uuid);
    if (player != null) {
      load(key, player);
      if (relay(uuid, SyncScope.PLAYER, uuid.toString(), id))
        return;
    }
    CoreMessenger.send(channel, CorePacket.SYNC, SyncScope.PLAYER, uuid.toString(), id);
  }

  public void invalidate(SyncKey.Server key, String serverId) {
    run(key, serverId);
    CoreMessenger.send(channel, CorePacket.SYNC, SyncScope.SERVER, serverId, CoreUtils.lower(key.id()));
  }

  @Override
  public void close() {
    entries.clear();
    executor.shutdown();
  }

  public void load(LRPlayer player) {
    for (Entry<P> entry : entries.values())
      if (entry.key() instanceof SyncKey.Player key)
        load(key, player);
  }

  public void receive(CoreBAIS in) throws IOException {
    SyncScope scope = in.readEnum(SyncScope.class);
    String target = in.readUTF();
    Entry<P> entry = entries.get(in.readUTF());
    if (entry == null)
      return;
    switch (entry.key()) {
      case SyncKey.Player key when scope == SyncScope.PLAYER -> {
        LRPlayer player = players.apply(UUID.fromString(target));
        if (player != null)
          load(key, player);
      }
      case SyncKey.Server key when scope == SyncScope.SERVER -> run(key, target);
      default -> {}
    }
  }

  protected abstract P checkPlugin(Object plugin) throws IllegalArgumentException;

  protected abstract boolean relay(UUID uuid, SyncScope scope, String target, String keyId);

  protected void unregisterAll(P plugin) {
    entries.values().removeIf(entry -> entry.plugin() == plugin);
  }

  private void load(SyncKey.Player key, LRPlayer player) {
    submit(key, () -> key.loader().accept(player));
  }

  private void run(SyncKey.Server key, String id) {
    submit(key, () -> key.loader().accept(id));
  }

  private void submit(SyncKey key, Runnable task) {
    executor.execute(() -> {
      try {
        task.run();
      } catch (RuntimeException e) {
        logger.log(System.Logger.Level.ERROR, "Sync failed: " + key.id(), e);
      }
    });
  }
}
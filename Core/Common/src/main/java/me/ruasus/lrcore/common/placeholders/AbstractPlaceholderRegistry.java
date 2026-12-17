package me.ruasus.lrcore.common.placeholders;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.api.placeholders.PlaceholderRegistry;
import me.ruasus.lrcore.api.placeholders.PlaceholderResolver;
import me.ruasus.lrcore.common.apis.LRPlugin;
import me.ruasus.lrcore.common.managers.CoreUtils;

import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractPlaceholderRegistry<P> implements PlaceholderRegistry, AutoCloseable {
  private record Entry<P>(P plugin, PlaceholderResolver resolver) {}

  private static final System.Logger logger = System.getLogger(AbstractPlaceholderRegistry.class.getName());
  private final Map<String, Entry<P>> entries = new ConcurrentHashMap<>();
  private volatile Runnable listener;

  protected abstract P checkPlugin(Object plugin) throws IllegalArgumentException;

  public void register(LRPlugin plugin, String id, PlaceholderResolver resolver) {
    Objects.requireNonNull(plugin, "plugin");
    Objects.requireNonNull(id, "id");
    Objects.requireNonNull(resolver, "resolver");
    String key = CoreUtils.lower(id);
    synchronized (entries) {
      for (String existing : entries.keySet())
        if (key.startsWith(existing + "_") || existing.startsWith(key + "_"))
          throw new IllegalStateException("Placeholder id conflicts with: " + existing);
      if (entries.putIfAbsent(key, new Entry<>(checkPlugin(plugin), resolver)) != null)
        throw new IllegalStateException("Placeholder already registered: " + id);
    }
    changed();
  }

  @Override
  public String resolve(String id, LRPlayer player, String params) {
    Entry<P> entry = entries.get(CoreUtils.lower(id));
    if (entry == null)
      return null;
    try {
      return entry.resolver().resolve(player, params);
    } catch (Exception e) {
      logger.log(System.Logger.Level.ERROR, "Placeholder failed: " + id + " (plugin: " + entry.plugin() + ")", e);
      return null;
    }
  }

  @Override
  public void close() {
    entries.clear();
  }

  public Set<String> ids() {
    return Set.copyOf(entries.keySet());
  }

  public void onChanged(Runnable listener) {
    this.listener = listener;
  }

  private void changed() {
    Runnable l = listener;
    if (l != null)
      l.run();
  }

  protected void unregisterAll(P plugin) {
    boolean removed;
    synchronized (entries) {
      removed = entries.values().removeIf(entry -> entry.plugin() == plugin);
    }
    if (removed)
      changed();
  }
}
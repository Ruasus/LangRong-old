package me.ruasus.lrcore.common.events;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Supplier;

import me.ruasus.lrcore.api.events.EventBus;
import me.ruasus.lrcore.api.events.EventSubscription;
import me.ruasus.lrcore.api.events.LREvent;

public abstract class AbstractEventBus<P> implements EventBus, AutoCloseable {
  private final List<LREventSubscription<?>> subscriptions = new CopyOnWriteArrayList<>();
  private volatile Map<Class<?>, List<LREventSubscription<?>>> cache = new ConcurrentHashMap<>();

  protected abstract P checkPlugin(Object plugin) throws IllegalArgumentException;

  public <T extends LREvent> void post(final Class<T> type, final Supplier<? extends T> event) {
    List<LREventSubscription<?>> matched = resolve(type);
    if (matched.isEmpty())
      return;
    T created = event.get();
    for (LREventSubscription<?> subscription : matched)
      subscription.invoke(created);
  }

  @Override
  public <T extends LREvent> EventSubscription<T> subscribe(final Object plugin, final Class<T> eventClass, final Consumer<? super T> handler) {
    Objects.requireNonNull(plugin, "plugin");
    Objects.requireNonNull(eventClass, "eventClass");
    Objects.requireNonNull(handler, "handler");
    if (!eventClass.isInterface())
      throw new IllegalArgumentException("Class " + eventClass + " is not an interface");
    LREventSubscription<T> subscription = new LREventSubscription<>(this, eventClass, handler, checkPlugin(plugin));
    synchronized (subscriptions) {
      subscriptions.add(subscription);
      cache = new ConcurrentHashMap<>();
    }
    return subscription;
  }

  public void unregisterHandler(final LREventSubscription<?> handler) {
    synchronized (subscriptions) {
      subscriptions.remove(handler);
      cache = new ConcurrentHashMap<>();
    }
  }

  protected void unregisterHandlers(final P plugin) {
    for (LREventSubscription<?> subscription : subscriptions)
      if (subscription.getPlugin() == plugin)
        subscription.close();
  }

  @Override
  public void close() {
    for (LREventSubscription<?> subscription : subscriptions)
      subscription.close();
  }

  private List<LREventSubscription<?>> resolve(final Class<?> type) {
    return cache.computeIfAbsent(type, key -> {
      List<LREventSubscription<?>> result = new ArrayList<>();
      for (LREventSubscription<?> subscription : subscriptions)
        if (subscription.getEventClass().isAssignableFrom(key))
          result.add(subscription);
      return List.copyOf(result);
    });
  }
}
package me.ruasus.lrcore.common.events;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;

import me.ruasus.lrcore.api.events.EventSubscription;
import me.ruasus.lrcore.api.events.LREvent;

public class LREventSubscription<T extends LREvent> implements EventSubscription<T> {
  private static final System.Logger logger = System.getLogger(LREventSubscription.class.getName());
  private final AbstractEventBus<?> eventBus;
  private final AtomicBoolean active = new AtomicBoolean(true);
  private final Class<T> eventClass;
  private final Consumer<? super T> consumer;
  private final Object plugin;

  public LREventSubscription(final AbstractEventBus<?> eventBus, final Class<T> eventClass, final Consumer<? super T> consumer, final Object plugin) {
    this.eventBus = eventBus;
    this.eventClass = eventClass;
    this.consumer = consumer;
    this.plugin = plugin;
  }

  public void invoke(final LREvent event) {
    if (!active.get()) {
      return;
    }
    try {
      consumer.accept(eventClass.cast(event));
    } catch (Exception e) {
      logger.log(System.Logger.Level.ERROR, "Handler failed: " + eventClass.getName() + " (plugin: " + plugin + ")", e);
    }
  }

  @Override
  public Class<T> getEventClass() {
    return eventClass;
  }

  @Override
  public boolean isActive() {
    return active.get();
  }

  @Override
  public void close() {
    if (!active.getAndSet(false))
      return;
    eventBus.unregisterHandler(this);
  }

  @Override
  public Consumer<? super T> getHandler() {
    return consumer;
  }

  public Object getPlugin() {
    return plugin;
  }
}
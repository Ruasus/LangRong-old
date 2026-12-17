package me.ruasus.lrcore.api.events;

import java.util.function.Consumer;

public interface EventSubscription<T extends LREvent> extends AutoCloseable {
  boolean isActive();

  Class<T> getEventClass();

  Consumer<? super T> getHandler();

  @Override
  void close();
}
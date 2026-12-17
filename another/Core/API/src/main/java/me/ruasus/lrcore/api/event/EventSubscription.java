package me.ruasus.lrcore.api.event;

import java.util.function.Consumer;

public interface EventSubscription<T extends LREvent> extends AutoCloseable {
  /**
   * {@inheritDoc}
   */
  @Override
  void close();

  boolean isActive();

  Class<T> getEventClass();

  Consumer<? super T> getHandler();
}
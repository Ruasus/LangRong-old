package me.ruasus.lrcore.api.events;

import java.util.function.Consumer;

public interface EventBus {
  <T extends LREvent> EventSubscription<T> subscribe(Object plugin, Class<T> eventClass, Consumer<? super T> handler);
}
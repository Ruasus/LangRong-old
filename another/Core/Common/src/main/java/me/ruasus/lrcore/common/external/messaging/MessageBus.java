package me.ruasus.lrcore.common.external.messaging;

import java.util.function.Consumer;

public interface MessageBus {
  void subscribe(String channel, Consumer<String> handler);

  void publish(String channel, String payload);

  void close();
}
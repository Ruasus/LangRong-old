package me.ruasus.lrcore.api.event;

public interface Cancellable extends LREvent {
  boolean isCancelled();

  void setCancelled(boolean cancelled);
}
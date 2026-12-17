package me.ruasus.lrcore.common.external.event;

public abstract class EventDispatcher {
  private final AbsEventBus<?, ?> eventBus;

  protected EventDispatcher(final AbsEventBus<?, ?> eventBus) {
    this.eventBus = eventBus;
  }

  public AbsEventBus<?, ?> getEventBus() {
    return eventBus;
  }
}
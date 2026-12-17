package me.ruasus.lrcore.common.external.model.manager;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public abstract class SetManager<I> {
  private final Set<I> objects = ConcurrentHashMap.newKeySet();

  public final void add(I item) {
    this.objects.add(item);
  }

  public final void remove(I id) {
    this.objects.remove(id);
  }

  public final boolean contains(I item) {
    return this.objects.contains(item);
  }

  public final boolean isEmpty() {
    return this.objects.isEmpty();
  }

  public final Set<I> get() {
    return this.objects;
  }
}
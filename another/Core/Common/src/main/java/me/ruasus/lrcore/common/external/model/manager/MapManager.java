package me.ruasus.lrcore.common.external.model.manager;

import java.util.Collection;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public abstract class MapManager<I, T> {
  private final Map<I, T> objects = new ConcurrentHashMap<>();

  public final T get(I id) {
    return objects.get(id);
  }

  public final Map<I, T> getAll() {
    return objects;
  }

  public final Collection<T> values() {
    return objects.values();
  }

  public final void put(I id, T value) {
    objects.put(id, value);
  }

  public final void putAll(Map<I, T> values) {
    objects.putAll(values);
  }

  public final void remove(I id) {
    objects.remove(id);
  }
}
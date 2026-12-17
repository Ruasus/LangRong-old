package me.ruasus.lrcore.api;

public final class LRProvider {
  private static volatile LRCore instance;

  private LRProvider() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static LRCore get() {
    LRCore current = instance;
    if (current == null)
      throw new IllegalStateException("LRCore is not loaded.");
    return current;
  }

  static void register(LRCore langrong) {
    instance = langrong;
  }

  static void unregister() {
    instance = null;
  }
}
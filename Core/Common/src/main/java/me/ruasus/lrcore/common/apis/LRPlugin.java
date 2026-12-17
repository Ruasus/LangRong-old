package me.ruasus.lrcore.common.apis;

import java.util.Map;
import java.util.Set;

public interface LRPlugin {
  void onBat();

  default void onReload() {}

  default void onReloaded() {}

  default void onTat() {}

  default Set<String> dynamic(String file) {
    return null;
  }

  default Map<String, Set<String>> enums(String file) {
    return null;
  }

  default String[] extraYML() {
    return null;
  }
}
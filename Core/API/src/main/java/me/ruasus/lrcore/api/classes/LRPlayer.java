package me.ruasus.lrcore.api.classes;

import java.util.UUID;

public interface LRPlayer {
  <T> T extra(Class<T> key);

  boolean authed();

  Boolean vanished();

  String getAvatar();

  String getPrefix();

  String getSuffix();

  String getWorld();

  UUID getUUID();

  default LRServer<?> getNewServer() {
    return null;
  }

  default LRServer<?> getOldServer() {
    return null;
  }

  default String getName() {
    return "";
  }

  default String getPing() {
    return "";
  }
}
package me.ruasus.lrcore.api.classes;

import java.util.List;
import java.util.function.Supplier;

public interface LRServer<S> {
  <T> T extra(Class<T> key);

  <T> T extra(Class<T> key, Supplier<? extends T> factory);

  int getMaxPlayers();

  List<? extends LRPlayer> getOnlinePlayers();

  List<? extends LRPlayer> getUnauthPlayers();

  List<? extends LRPlayer> getVanishedPlayers();

  S getSession();

  String getDisplay();

  String getId();
}
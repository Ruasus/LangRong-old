package me.ruasus.lrcore.common.classes;

import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.Map;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.api.events.players.LRPlayerGetPrefixEvent;
import me.ruasus.lrcore.api.events.players.LRPlayerGetSuffixEvent;
import me.ruasus.lrcore.common.events.players.BaseLRPlayerGetPrefixEvent;
import me.ruasus.lrcore.common.events.players.BaseLRPlayerGetSuffixEvent;
import me.ruasus.lrcore.common.managers.CoreUtils;

public abstract class CorePlayer<S> implements LRPlayer {
  private final Map<Class<?>, Object> extras = new ConcurrentHashMap<>();
  private final S session;
  private volatile Boolean vanish;
  private volatile boolean auth = true; // Ignore case scenario mà timing với setAuth(false)
  private volatile String avatar = "";

  public CorePlayer(S session) {
    this.session = session;
  }

  protected static String formatPing(long ping) {
    String color = ping < 100 ? "green" : ping < 200 ? "yellow" : "red";
    return "<" + color + ">" + ping + "ms";
  }

  @Override
  public <T> T extra(Class<T> key) {
    return key.cast(extras.get(key));
  }

  public <T> T extra(Class<T> key, Supplier<? extends T> factory) {
    return key.cast(extras.computeIfAbsent(key, k -> factory.get()));
  }

  @Override
  public Boolean vanished() {
    return vanish;
  }

  @Override
  public boolean authed () {
    return auth;
  }

  @Override
  public String getAvatar() {
    return avatar;
  }

  @Override
  public String getPrefix() {
    BaseLRPlayerGetPrefixEvent event = new BaseLRPlayerGetPrefixEvent(this);
    CoreUtils.post(LRPlayerGetPrefixEvent.class , () -> event);
    return event.value();
  }

  @Override
  public String getSuffix() {
    BaseLRPlayerGetSuffixEvent event = new BaseLRPlayerGetSuffixEvent(this);
    CoreUtils.post(LRPlayerGetSuffixEvent.class , () -> event);
    return event.value();
  }

  public S getSession() {
    return session;
  }

  public void setAuth(boolean auth) {
    this.auth = auth;
  }

  public void setAvatar(String value) {
    this.avatar = value != null ? value : "";
  }

  public void setVanish(boolean vanish) {
    this.vanish = vanish;
  }
}
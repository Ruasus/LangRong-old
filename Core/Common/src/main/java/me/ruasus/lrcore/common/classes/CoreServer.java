package me.ruasus.lrcore.common.classes;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Supplier;

import me.ruasus.lrcore.api.classes.LRServer;
import me.ruasus.lrcore.common.managers.CoreUtils;

public class CoreServer<S, P> implements LRServer<S> {
  private final CopyOnWriteArrayList<CorePlayer<P>> onlinePlayers = new CopyOnWriteArrayList<>();
  private final CopyOnWriteArrayList<CorePlayer<P>> unauthPlayers = new CopyOnWriteArrayList<>();
  private final CopyOnWriteArrayList<CorePlayer<P>> vanishedPlayers = new CopyOnWriteArrayList<>();
  private final Map<Class<?>, Object> extras = new ConcurrentHashMap<>();
  private final S session;
  private String id;
  private int maxPlayers = 0;
  private String display;

  public CoreServer(S session, String id) {
    this.session = session;
    setId(id);
  }

  private static <P> void set(CopyOnWriteArrayList<CorePlayer<P>> list, CorePlayer<P> player, boolean in) {
    if (in)
      list.addIfAbsent(player);
    else
      list.remove(player);
  }

  @Override
  public <T> T extra(Class<T> key) {
    return key.cast(extras.get(key));
  }

  @Override
  public <T> T extra(Class<T> key, Supplier<? extends T> factory) {
    return key.cast(extras.computeIfAbsent(key, k -> factory.get()));
  }

  @Override
  public int getMaxPlayers() {
    return maxPlayers;
  }

  @Override
  public List<CorePlayer<P>> getOnlinePlayers() {
    return Collections.unmodifiableList(onlinePlayers);
  }

  @Override
  public List<CorePlayer<P>> getUnauthPlayers() {
    return Collections.unmodifiableList(unauthPlayers);
  }

  @Override
  public List<CorePlayer<P>> getVanishedPlayers() {
    return Collections.unmodifiableList(vanishedPlayers);
  }

  @Override
  public S getSession() {
    return session;
  }

  @Override
  public String getDisplay() {
    return display != null ? display : id;
  }

  @Override
  public String getId() {
    return id;
  }

  public void update(CorePlayer<P> player) {
    boolean authed = player.authed();
    boolean vanished = player.vanished() == Boolean.TRUE;
    set(onlinePlayers, player, authed && !vanished);
    set(unauthPlayers, player, !authed);
    set(vanishedPlayers, player, vanished);
  }

  public void remove(CorePlayer<P> player) {
    onlinePlayers.remove(player);
    unauthPlayers.remove(player);
    vanishedPlayers.remove(player);
  }

  public void setDisplay(String display) {
    this.display = display != null ? display + "<reset>" : null;
  }

  public void setMaxPlayers(int value) {
    this.maxPlayers = value;
  }

  public void setId(String id) {
    this.id = CoreUtils.lower(id);
  }
}
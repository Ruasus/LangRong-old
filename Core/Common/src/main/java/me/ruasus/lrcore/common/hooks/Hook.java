package me.ruasus.lrcore.common.hooks;

public abstract class Hook<P> {
  public final P plugin;

  public Hook() {
    this.plugin = null;
  }

  public Hook(final P plugin) {
    this.plugin = plugin;
  }

  public String getId() {
    return null;
  }

  public void enable() {}

  public void disable() {}
}
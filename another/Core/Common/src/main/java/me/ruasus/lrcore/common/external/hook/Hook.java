package me.ruasus.lrcore.common.external.hook;

public abstract class Hook<P> {
  public final P plugin;

  public Hook(final P plugin) {
    this.plugin = plugin;
  }

  public Hook() {
    this.plugin = null;
  }

  public abstract String getId();

  public void enable() {}

  public void disable() {}
}
package me.ruasus.lrcore.common.external.model;

import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import net.kyori.adventure.text.Component;

public abstract class AbsAudience<P extends PureLRPlugin<?>> {
  private final P plugin;

  public AbsAudience(P plugin) {
    this.plugin = plugin;
  }

  public abstract boolean hasPermission(String permission);

  public abstract void sendMessage(Component message);

  protected final P getPlugin() {
    return plugin;
  }
}
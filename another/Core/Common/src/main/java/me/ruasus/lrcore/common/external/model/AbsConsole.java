package me.ruasus.lrcore.common.external.model;

import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;

public abstract class AbsConsole<P extends PureLRPlugin<?>> extends AbsAudience<P> {
  public AbsConsole(P plugin) {
    super(plugin);
  }

  @Override
  public final boolean hasPermission(String permission) {
    return true;
  }
}
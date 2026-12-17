package me.ruasus.lrcore.common.internal.backend.model;

import java.util.UUID;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.internal.global.model.PurePlayer;
import me.ruasus.lrcore.common.internal.global.plugin.PureCore;

public abstract class AbsPlayer<P extends PureCore<?>> extends PurePlayer<P> {
  public AbsPlayer(P plugin, UUID uuid) {
    super(plugin, uuid);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final LRServer getCurrentServer() {
    String id = getPlugin().getYAMLManager().scalar("config", "id");
    return id != null ? getPlugin().getServerManager().getServer(id) : null;
  }
}
package me.ruasus.lrcore.common.internal.global.model.manager.player;

import java.util.UUID;

import me.ruasus.lrcore.api.model.manager.player.LRPlayerManager;
import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.internal.global.model.PurePlayer;

public class ImplLRPlayerManager extends MapManager<UUID, PurePlayer<?>> implements LRPlayerManager {
  /**
   * {@inheritDoc}
   */
  @Override
  public PurePlayer<?> getPlayer(UUID uuid) {
    return get(uuid);
  }

  public void putPlayer(UUID uuid, PurePlayer<?> player) {
    put(uuid, player);
  }
}
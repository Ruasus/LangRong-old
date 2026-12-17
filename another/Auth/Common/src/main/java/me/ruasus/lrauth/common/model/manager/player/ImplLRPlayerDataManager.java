package me.ruasus.lrauth.common.model.manager.player;

import java.util.UUID;

import me.ruasus.lrauth.api.model.AuthPlayerData;
import me.ruasus.lrauth.api.model.manager.player.AuthPlayerDataManager;
import me.ruasus.lrcore.common.external.model.manager.MapManager;

public class ImplLRPlayerDataManager extends MapManager<UUID, AuthPlayerData> implements AuthPlayerDataManager {
  /**
   * {@inheritDoc}
   */
  @Override
  public AuthPlayerData getData(UUID uuid) {
    return get(uuid);
  }

  public void putData(UUID uuid, AuthPlayerData data) {
    put(uuid, data);
  }
}
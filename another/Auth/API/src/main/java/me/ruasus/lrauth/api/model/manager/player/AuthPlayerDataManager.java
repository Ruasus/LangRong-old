package me.ruasus.lrauth.api.model.manager.player;

import java.util.UUID;

import me.ruasus.lrauth.api.model.AuthPlayerData;

public interface AuthPlayerDataManager {
  AuthPlayerData getData(UUID uuid);
}
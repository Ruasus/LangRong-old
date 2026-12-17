package me.ruasus.lrcore.api.model.manager.player;

import java.util.UUID;

import me.ruasus.lrcore.api.model.LRPlayer;

public interface LRPlayerManager {
  LRPlayer getPlayer(UUID uuid);
}
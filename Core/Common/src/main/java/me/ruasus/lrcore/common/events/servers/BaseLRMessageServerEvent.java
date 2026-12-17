package me.ruasus.lrcore.common.events.servers;

import java.util.List;

import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.api.events.servers.LRMessageServerEvent;

public class BaseLRMessageServerEvent implements LRMessageServerEvent {
  private final List<? extends LRPlayer> playerList;

  public BaseLRMessageServerEvent(final List<? extends LRPlayer> playerList) {
    this.playerList = playerList;
  }

  @Override
  public List<? extends LRPlayer> getPlayerList() {
    return playerList;
  }
}
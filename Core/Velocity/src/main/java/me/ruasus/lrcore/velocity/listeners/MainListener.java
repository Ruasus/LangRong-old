package me.ruasus.lrcore.velocity.listeners;

import java.io.IOException;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.connection.LoginEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.Player;

import me.ruasus.lrcore.api.events.players.LRPlayerWorldChangedEvent;
import me.ruasus.lrcore.common.apis.enums.CorePacket;
import me.ruasus.lrcore.common.events.players.BaseLRPlayerWorldChangedEvent;
import me.ruasus.lrcore.common.managers.CoreBAIS;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcore.velocity.managers.BaseCache;

public class MainListener extends BaseListener {
  public MainListener(BasePlugin plugin) {
    super(plugin);
  }

  @Override
  protected void onPacket(Player player, CoreBAIS in) throws IOException {
    switch (in.readEnum(CorePacket.class)) {
      case WORLD -> {
        BasePlayer lp = BaseCache.getPlayer(player);
        if (lp == null)
          return;
        String world = in.readUTF();
        if (world.equals(lp.getWorld()))
          return;
        lp.setWorld(world);
        CoreUtils.post(LRPlayerWorldChangedEvent.class, () -> new BaseLRPlayerWorldChangedEvent(lp));
      } case SYNC -> BaseCache.sync.receive(in);
      default -> {}
    }
  }

  @Subscribe(priority = Short.MAX_VALUE)
  public void onLogin(LoginEvent event) {
    BaseCache.putPlayer(event.getPlayer());
  }

  @Subscribe(priority = Short.MIN_VALUE)
  public void onDisconnect(DisconnectEvent event) {
    BaseCache.removePlayer(event.getPlayer());
  }

  @Subscribe(priority = Short.MAX_VALUE)
  public void onServerPostConnect(ServerPostConnectEvent event) {
    BaseCache.updateServer(event);
    plugin.send(event.getPlayer(), CorePacket.WORLD);
  }
}
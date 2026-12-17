package me.ruasus.lrauth.velocity.listeners;

import java.io.IOException;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.command.CommandExecuteEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.event.player.ServerPreConnectEvent;
import com.velocitypowered.api.proxy.Player;

import me.ruasus.lrauth.api.events.players.LRPlayerAuthChangedEvent;
import me.ruasus.lrauth.api.managers.Utils;
import me.ruasus.lrauth.common.api.enums.AuthPacket;
import me.ruasus.lrauth.common.events.players.BaseLRPlayerAuthChangedEvent;
import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.managers.CoreBAIS;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcore.velocity.listeners.BaseListener;
import me.ruasus.lrcore.velocity.managers.BaseCache;

public class MainListener extends BaseListener {
  public MainListener(BasePlugin plugin) {
    super(plugin);
  }

  private boolean isUnauth(Player player) {
    BasePlayer lp = BaseCache.getPlayer(player);
    return lp == null || !lp.authed();
  }

  @Override
  protected void onPacket(Player player, CoreBAIS in) throws IOException {
    switch (in.readEnum(AuthPacket.class)) {
      case CHANGE -> {
        BasePlayer lp = BaseCache.getPlayer(player);
        lp.setAuth(in.readBoolean());
        CoreUtils.post(LRPlayerAuthChangedEvent.class, () -> new BaseLRPlayerAuthChangedEvent(lp));
      } default -> {}
    }
  }

  @Subscribe(priority = Short.MAX_VALUE)
  @SuppressWarnings("deprecation")
  public void onPlayerChat(PlayerChatEvent event) {
    if (isUnauth(event.getPlayer()))
      event.setResult(PlayerChatEvent.ChatResult.denied());
  }

  @Subscribe(priority = Short.MAX_VALUE)
  public void onCommandExecute(CommandExecuteEvent event) {
    if (event.getCommandSource() instanceof Player player && isUnauth(player) && !Utils.getCommands().contains(CoreUtils.lower(event.getCommand().split(" ", 2)[0])))
      event.setResult(CommandExecuteEvent.CommandResult.denied());
  }

  @Subscribe(priority = Short.MAX_VALUE)
  public void onServerPostConnect(ServerPostConnectEvent event) {
    plugin.send(event.getPlayer(), AuthPacket.ASK, event.getPreviousServer() == null);
  }

  @Subscribe(priority = Short.MAX_VALUE)
  public void onServerPreConnect(ServerPreConnectEvent event) {
    if (event.getPreviousServer() != null && isUnauth(event.getPlayer()))
      event.setResult(ServerPreConnectEvent.ServerResult.denied());
  }
}
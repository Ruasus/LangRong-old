package me.ruasus.lrcustom.velocity.listeners;

import java.io.IOException;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import me.ruasus.lrcore.common.managers.CoreBAIS;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcore.velocity.listeners.BaseListener;
import me.ruasus.lrcore.velocity.managers.BaseCache;
import me.ruasus.lrcore.velocity.managers.BaseMessage;
import me.ruasus.lrcustom.common.api.enums.CustomPacket;
import me.ruasus.lrcustom.velocity.managers.UtilsManager;

public class MainListener extends BaseListener {
  public MainListener(BasePlugin plugin) {
    super(plugin);
  }

  @Override
  protected void onPacket(Player player, CoreBAIS in) throws IOException {
    switch (in.readEnum(CustomPacket.class)) {
      case SWITCH -> {
        if (!in.readBoolean())
          UtilsManager.announceJoin(plugin, BaseCache.getPlayer(player));
      }
    }
  }

  @Subscribe
  @SuppressWarnings("deprecation")
  public void onPlayerChat(PlayerChatEvent event) {
    if (!event.getResult().isAllowed())
      return;
    event.setResult(PlayerChatEvent.ChatResult.denied());
    BaseMessage.broadcast(plugin, event.getPlayer(), null, "sender.message.chat", Placeholder.unparsed("message", event.getMessage()));
  }

  @Subscribe
  public void onDisconnect(DisconnectEvent event) {
    Player player = event.getPlayer();
    BasePlayer lp = BaseCache.getPlayer(player);
    if (lp != null && lp.authed())
      UtilsManager.announceQuit(plugin, player, lp.vanished() == Boolean.TRUE);
  }

  @Subscribe
  public void onServerPostConnect(ServerPostConnectEvent event) {
    plugin.send(event.getPlayer(), CustomPacket.SWITCH);
  }
}
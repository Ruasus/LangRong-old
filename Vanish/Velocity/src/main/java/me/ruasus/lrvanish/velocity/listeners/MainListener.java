package me.ruasus.lrvanish.velocity.listeners;

import com.velocitypowered.api.event.EventTask;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.connection.DisconnectEvent;
import com.velocitypowered.api.event.player.PlayerChatEvent;
import com.velocitypowered.api.event.player.ServerPostConnectEvent;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcore.velocity.listeners.BaseListener;
import me.ruasus.lrcore.velocity.managers.BaseCache;
import me.ruasus.lrcore.velocity.managers.BaseMessage;
import me.ruasus.lrvanish.common.api.enums.VanishPacket;
import me.ruasus.lrvanish.velocity.managers.CacheManager;
import me.ruasus.lrvanish.velocity.tasks.JoinTask;

public class MainListener extends BaseListener {
  public MainListener(BasePlugin plugin) {
    super(plugin);
  }

  @Subscribe (priority = Short.MAX_VALUE)
  @SuppressWarnings("deprecation")
  public void onPlayerChat(PlayerChatEvent event) {
    if (!event.getResult().isAllowed())
      return;
    Player player = event.getPlayer();
    BasePlayer lp = BaseCache.getPlayer(player);
    if (lp.vanished() == Boolean.TRUE && lp.authed()) {
      BaseMessage.sendServer(plugin, player, true, "sender.message.silent_message", Placeholder.unparsed("message", event.getMessage()));
      event.setResult(PlayerChatEvent.ChatResult.denied());
    }
  }

  @Subscribe(priority = Short.MAX_VALUE)
  public void onDisconnect(DisconnectEvent event) {
    Player player = event.getPlayer();
    BasePlayer lp = BaseCache.getPlayer(player);
    if (lp == null || lp.vanished() == null)
      return;
    CacheManager.putVanished(player.getUniqueId(), lp.vanished());
  }

  @Subscribe(priority = Short.MAX_VALUE)
  public EventTask onServerPostConnect(ServerPostConnectEvent event) {
    Player player = event.getPlayer();
    BasePlayer lp = BaseCache.getPlayer(player);
     Boolean vanished = lp.vanished();
    if (vanished == null)
      return JoinTask.run(plugin, lp);
    plugin.send(player, VanishPacket.SYNC, vanished);
    return null;
  }
}
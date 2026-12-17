package me.ruasus.lrvanish.velocity.tasks;

import java.util.UUID;

import com.velocitypowered.api.event.EventTask;
import com.velocitypowered.api.proxy.Player;
import org.slf4j.event.Level;

import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcore.velocity.managers.BaseMessage;
import me.ruasus.lrvanish.api.events.players.LRPlayerVanishChangedEvent;
import me.ruasus.lrvanish.common.api.enums.VanishPacket;
import me.ruasus.lrvanish.common.events.players.BaseLRPlayerVanishChangedEvent;
import me.ruasus.lrvanish.velocity.managers.CacheManager;
import me.ruasus.lrvanish.velocity.managers.ManagerRDBMS;

public class JoinTask {
  private static void apply(BasePlugin plugin, BasePlayer lp, boolean vanished) {
    lp.setVanish(vanished);
    plugin.send(lp.getSession(), VanishPacket.SYNC, vanished);
    if (!vanished)
      return;
    CoreUtils.post(LRPlayerVanishChangedEvent.class, () -> new BaseLRPlayerVanishChangedEvent(lp, false, LRPlayerVanishChangedEvent.Cause.LOAD));
  }

  public static EventTask run(BasePlugin plugin, BasePlayer lp) {
    Player player = lp.getSession();
    UUID uuid = player.getUniqueId();
    Boolean cached = CacheManager.getVanished(uuid);
    if (cached != null) {
      apply(plugin, lp, cached);
      return null;
    }
    return EventTask.async(() -> {
      try {
        apply(plugin, lp, ManagerRDBMS.vanished(uuid));
      } catch (Exception e) {
        BaseMessage.log(plugin, Level.ERROR, "Failed to load vanish:", uuid, e);
      }
    });
  }
}
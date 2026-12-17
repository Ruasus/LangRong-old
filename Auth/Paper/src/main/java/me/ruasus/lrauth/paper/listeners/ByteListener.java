package me.ruasus.lrauth.paper.listeners;

import java.io.IOException;

import org.bukkit.entity.Player;

import me.ruasus.lrauth.paper.managers.UtilsManager;
import me.ruasus.lrauth.paper.tasks.JoinTask;
import me.ruasus.lrauth.common.api.enums.AuthPacket;
import me.ruasus.lrcore.common.managers.CoreBAIS;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.listeners.BaseByteListener;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseYML;

public class ByteListener extends BaseByteListener {
  public ByteListener(BasePlugin plugin) {
    super(plugin);
  }

  @Override
  protected void onPacket(Player player, CoreBAIS in) throws IOException {
    BasePlayer lp = BaseCache.getPlayer(player);
    switch (in.readEnum(AuthPacket.class)) {
      case ASK -> {
        if (in.readBoolean() || BaseYML.getBoolean(plugin, "config", "force_request"))
          UtilsManager.authChange(plugin, player, lp, false);
        else {
          JoinTask.run(plugin, player, lp, false);
          UtilsManager.authChange(plugin, player, lp, true);
        }
      } default -> {}
    }
  }
}
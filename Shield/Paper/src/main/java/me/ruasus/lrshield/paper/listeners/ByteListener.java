package me.ruasus.lrshield.paper.listeners;

import java.io.IOException;

import org.bukkit.entity.Player;

import me.ruasus.lrcore.common.managers.CoreBAIS;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.listeners.BaseByteListener;
import me.ruasus.lrshield.common.api.enums.ShieldPacket;

public class ByteListener extends BaseByteListener {
  public ByteListener(BasePlugin plugin) {
    super(plugin);
  }

  @Override
  protected void onPacket(Player player, CoreBAIS in) throws IOException {
    switch (in.readEnum(ShieldPacket.class)) {
      case UPDATE -> player.updateCommands();
    }
  }
}
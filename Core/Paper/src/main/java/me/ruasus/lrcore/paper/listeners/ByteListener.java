package me.ruasus.lrcore.paper.listeners;

import java.io.IOException;

import org.bukkit.entity.Player;

import me.ruasus.lrcore.common.apis.enums.CorePacket;
import me.ruasus.lrcore.common.managers.CoreBAIS;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.managers.BaseCache;

public class ByteListener extends BaseByteListener {
  public ByteListener(BasePlugin plugin) {
    super(plugin);
  }

  @Override
  protected void onPacket(Player player, CoreBAIS in) throws IOException {
    switch (in.readEnum(CorePacket.class)) {
      case WORLD -> plugin.send(player, CorePacket.WORLD, player.getWorld().getName());
      case SYNC -> BaseCache.sync.receive(in);
      default -> {}
    }
  }
}
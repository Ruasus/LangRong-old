package me.ruasus.lrcustom.paper.listeners;

import java.io.IOException;

import org.bukkit.entity.Player;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.managers.CoreBAIS;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.listeners.BaseByteListener;
import me.ruasus.lrcustom.common.api.enums.CustomPacket;

public class ByteListener extends BaseByteListener {
  public ByteListener(BasePlugin plugin) {
    super(plugin);
  }

  @Override
  protected void onPacket(Player player, CoreBAIS in) throws IOException {
    switch (in.readEnum(CustomPacket.class)) {
      case SWITCH -> plugin.send(player, CustomPacket.SWITCH, LRProvider.get().authRequested());
    }
  }
}
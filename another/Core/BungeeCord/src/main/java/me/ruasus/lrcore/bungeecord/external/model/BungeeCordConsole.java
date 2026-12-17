package me.ruasus.lrcore.bungeecord.external.model;

import net.kyori.adventure.text.Component;
import me.ruasus.lrcore.bungeecord.internal.plugin.CoreBungeeCord;
import me.ruasus.lrcore.common.external.model.AbsConsole;

public class BungeeCordConsole extends AbsConsole<CoreBungeeCord> {
  public BungeeCordConsole(CoreBungeeCord plugin) {
    super(plugin);
  }

  @Override
  public void sendMessage(Component message) {
    // TODO Later
  }
}
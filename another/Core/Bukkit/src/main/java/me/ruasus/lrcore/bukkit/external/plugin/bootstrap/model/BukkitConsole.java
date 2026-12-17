package me.ruasus.lrcore.bukkit.external.plugin.bootstrap.model;

import net.kyori.adventure.text.Component;
import me.ruasus.lrcore.bukkit.internal.plugin.CoreBukkit;
import me.ruasus.lrcore.common.external.model.AbsConsole;

public class BukkitConsole extends AbsConsole<CoreBukkit<?>> {
  public BukkitConsole(CoreBukkit<?> plugin) {
    super(plugin);
  }

  @Override
  public void sendMessage(Component message) {
    // TODO Later
  }
}
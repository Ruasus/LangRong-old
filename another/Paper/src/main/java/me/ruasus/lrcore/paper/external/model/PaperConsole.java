package me.ruasus.lrcore.paper.external.model;

import org.bukkit.Bukkit;

import net.kyori.adventure.text.Component;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.model.BukkitConsole;
import me.ruasus.lrcore.bukkit.internal.plugin.CoreBukkit;

public final class PaperConsole extends BukkitConsole {
  public PaperConsole(CoreBukkit plugin) {
    super(plugin);
  }

  @Override
  public void sendMessage(Component message) {
    Bukkit.getConsoleSender().sendMessage(message);
  }
}
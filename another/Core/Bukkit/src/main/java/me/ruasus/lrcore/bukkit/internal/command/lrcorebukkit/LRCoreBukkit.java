package me.ruasus.lrcore.bukkit.internal.command.lrcorebukkit;

import me.ruasus.lrcore.bukkit.internal.command.BaseCommand;
import me.ruasus.lrcore.bukkit.internal.plugin.CoreBukkit;
import me.ruasus.lrcore.common.external.command.CommandNode;
import me.ruasus.lrcore.common.external.command.Commands;

public final class LRCoreBukkit extends BaseCommand {
  public LRCoreBukkit(CoreBukkit plugin) {
    super(plugin, CommandNode.literal("lrcorebukkit").permission("langrong.core.lrcorebukkit")
      .then(Commands.reload(plugin, "core")));
  }
}
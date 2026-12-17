package me.ruasus.lrcore.paper.commands.lrcorepaper.arg.meta;

import org.bukkit.command.CommandSender;

import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrcore.paper.commands.lrcorepaper.arg.meta.setdisplay.SetDisplay;

public final class Meta {
  private Meta() {}

  public static CommandNode<CommandSender> node(BasePlugin plugin) {
    return Nodes.literal("meta").permission("langrong.core.meta")
      .then(SetDisplay.node(plugin));
  }
}
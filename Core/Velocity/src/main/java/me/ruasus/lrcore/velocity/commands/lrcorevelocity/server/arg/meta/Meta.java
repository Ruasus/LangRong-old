package me.ruasus.lrcore.velocity.commands.lrcorevelocity.server.arg.meta;

import com.velocitypowered.api.command.CommandSource;

import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.Nodes;
import me.ruasus.lrcore.velocity.commands.lrcorevelocity.server.arg.meta.setdisplay.SetDisplay;

public final class Meta {
  private Meta() {}

  public static CommandNode<CommandSource> node(BasePlugin plugin) {
    return Nodes.literal("meta")
      .then(SetDisplay.node(plugin));
  }
}
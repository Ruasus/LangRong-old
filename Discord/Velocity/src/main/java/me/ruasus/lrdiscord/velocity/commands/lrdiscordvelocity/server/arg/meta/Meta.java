package me.ruasus.lrdiscord.velocity.commands.lrdiscordvelocity.server.arg.meta;

import com.velocitypowered.api.command.CommandSource;

import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.Nodes;
import me.ruasus.lrdiscord.velocity.commands.lrdiscordvelocity.server.arg.meta.setchatwebhook.SetChatWebhook;
import me.ruasus.lrdiscord.velocity.commands.lrdiscordvelocity.server.arg.meta.setconsolewebhook.SetConsoleWebhook;

public final class Meta {
  private Meta() {}

  public static CommandNode<CommandSource> node(BasePlugin plugin) {
    return Nodes.literal("meta")
      .then(SetChatWebhook.node(plugin))
      .then(SetConsoleWebhook.node(plugin));
  }
}
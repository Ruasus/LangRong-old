package me.ruasus.lrdiscord.paper.commands.lrdiscordpaper.arg.meta;

import org.bukkit.command.CommandSender;

import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrdiscord.paper.commands.lrdiscordpaper.arg.meta.setchatwebhook.SetChatWebhook;
import me.ruasus.lrdiscord.paper.commands.lrdiscordpaper.arg.meta.setconsolewebhook.SetConsoleWebhook;

public final class Meta {
  private Meta() {}

  public static CommandNode<CommandSender> node(BasePlugin plugin) {
    return Nodes.literal("meta").permission("langrong.discord.meta")
      .then(SetChatWebhook.node(plugin))
      .then(SetConsoleWebhook.node(plugin));
  }
}
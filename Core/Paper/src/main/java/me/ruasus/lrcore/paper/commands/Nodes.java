package me.ruasus.lrcore.paper.commands;

import java.util.Collection;
import java.util.function.BiFunction;

import org.bukkit.command.CommandSender;

import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public final class Nodes {
  private Nodes() {}

  public static CommandNode<CommandSender> argument(BiFunction<CommandSender, String, Collection<String>> suggestions) {
    return CommandNode.argument(suggestions);
  }

  public static CommandNode<CommandSender> literal(String name) {
    return CommandNode.literal(name);
  }

  public static CommandNode<CommandSender> reload(BasePlugin plugin, String name) {
    return literal("reload").permission("langrong." + name + ".reload").executes((sender, args) -> {
      if (!args.isEmpty())
        return;
      plugin.reload();
      BaseMessage.send(plugin, sender, "sender.message.plugin_reloaded");
    });
  }
}
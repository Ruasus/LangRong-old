package me.ruasus.lrcore.velocity.commands;

import java.util.Collection;
import java.util.function.BiFunction;

import com.velocitypowered.api.command.CommandSource;

import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.managers.BaseMessage;

public final class Nodes {
  private Nodes() {}

  public static CommandNode<CommandSource> argument(BiFunction<CommandSource, String, Collection<String>> suggestions) {
    return CommandNode.argument(suggestions);
  }

  public static CommandNode<CommandSource> literal(String name) {
    return CommandNode.literal(name);
  }

  public static CommandNode<CommandSource> reload(BasePlugin plugin, String name) {
    return literal("reload").permission("langrong." + name + ".reload").executes((sender, args) -> {
      if (!args.isEmpty())
        return;
      plugin.reload();
      BaseMessage.send(plugin, sender, "sender.message.plugin_reloaded");
    });
  }
}
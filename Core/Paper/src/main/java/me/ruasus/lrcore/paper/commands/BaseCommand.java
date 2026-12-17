package me.ruasus.lrcore.paper.commands;

import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;

import me.ruasus.lrcore.common.commands.CommandDispatcher;
import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.common.managers.CorePerms;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public class BaseCommand implements CommandExecutor, TabCompleter {
  private final CommandDispatcher<CommandSender> dispatcher;

  public BaseCommand(BasePlugin plugin, CommandNode<CommandSender> root) {
    dispatcher = new CommandDispatcher<>(
      root,
      (sender, permission) -> CorePerms.has(sender::hasPermission, permission),
      (sender, key) -> BaseMessage.send(plugin, sender, key)
    );
    PluginCommand command = plugin.getCommand(root.name());
    command.setExecutor(this);
    command.setTabCompleter(this);
  }

  @Override
  public final boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
    dispatcher.execute(sender, List.of(args));
    return true;
  }

  @Override
  public final List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
    return dispatcher.complete(sender, List.of(args));
  }
}
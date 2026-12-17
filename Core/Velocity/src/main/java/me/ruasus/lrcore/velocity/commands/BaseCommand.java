package me.ruasus.lrcore.velocity.commands;

import java.util.List;

import com.velocitypowered.api.command.CommandManager;
import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.command.RawCommand;

import me.ruasus.lrcore.common.commands.CommandDispatcher;
import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.common.managers.CorePerms;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.managers.BaseMessage;

public class BaseCommand implements RawCommand {
  private final CommandDispatcher<CommandSource> dispatcher;

  public BaseCommand(BasePlugin plugin, CommandNode<CommandSource> root) {
    dispatcher = new CommandDispatcher<>(
      root,
      (sender, permission) -> CorePerms.has(sender::hasPermission, permission),
      (sender, key) -> BaseMessage.send(plugin, sender, key)
    );
    CommandManager manager = plugin.proxy.getCommandManager();
    manager.register(manager.metaBuilder(root.name()).build(), this);
  }

  @Override
  public final void execute(Invocation invocation) {
    String arguments = invocation.arguments();
    dispatcher.execute(invocation.source(), arguments.isBlank() ? List.of() : List.of(arguments.split(" ")));
  }

  @Override
  public final List<String> suggest(Invocation invocation) {
    return dispatcher.complete(invocation.source(), List.of(invocation.arguments().split(" ", -1)));
  }
}
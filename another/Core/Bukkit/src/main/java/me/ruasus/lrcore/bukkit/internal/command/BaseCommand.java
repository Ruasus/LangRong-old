package me.ruasus.lrcore.bukkit.internal.command;

import java.util.List;

import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.PluginCommand;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import me.ruasus.lrcore.bukkit.internal.plugin.CoreBukkit;
import me.ruasus.lrcore.common.external.command.CommandDispatcher;
import me.ruasus.lrcore.common.external.command.CommandNode;
import me.ruasus.lrcore.common.external.model.AbsAudience;

public class BaseCommand implements CommandExecutor, TabCompleter {
  private final CommandDispatcher dispatcher;
  private final CoreBukkit plugin;

  public BaseCommand(CoreBukkit plugin, CommandNode root) {
    this.plugin = plugin;
    this.dispatcher = new CommandDispatcher(root);
    PluginCommand command = plugin.getBootstrap().getCommand(root.name());
    command.setExecutor(this);
    command.setTabCompleter(this);
  }

  @Override
  public final boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
    dispatcher.execute(resolve(sender), List.of(args));
    return true;
  }

  @Override
  public final List<String> onTabComplete(CommandSender sender, Command command, String label, String[] args) {
    return dispatcher.complete(resolve(sender), List.of(args));
  }

  private AbsAudience<?> resolve(CommandSender sender) {
    if (sender instanceof Player player)
      return plugin.getPlayerManager().getPlayer(player.getUniqueId());
    return plugin.getBootstrap().getConsole();
  }
}
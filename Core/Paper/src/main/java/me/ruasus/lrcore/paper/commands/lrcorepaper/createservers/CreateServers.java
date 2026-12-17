package me.ruasus.lrcore.paper.commands.lrcorepaper.createservers;

import org.bukkit.command.CommandSender;

import me.ruasus.lrcore.common.classes.CoreServer;
import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.common.managers.CoreRDBMS;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public final class CreateServers {
  private CreateServers() {}

  public static CommandNode<CommandSender> node(BasePlugin plugin) {
    return Nodes.literal("createservers").permission("langrong.core.createservers")
      .executes((sender, args) -> {
        if (args.isEmpty())
          return;
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
          for (String arg : args) {
            String id = CoreUtils.lower(arg);
            BaseMessage.send(plugin, sender, CoreRDBMS.createServer(id) ? "sender.message.server_created" : "sender.message.server_exists", BaseMessage.serverResolver(new CoreServer<>(null, id)));
          }
        });
      });
  }
}
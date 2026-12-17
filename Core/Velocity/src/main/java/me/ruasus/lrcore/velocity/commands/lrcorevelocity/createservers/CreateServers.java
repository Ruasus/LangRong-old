package me.ruasus.lrcore.velocity.commands.lrcorevelocity.createservers;

import com.velocitypowered.api.command.CommandSource;

import me.ruasus.lrcore.common.classes.CoreServer;
import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.common.managers.CoreRDBMS;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.Nodes;
import me.ruasus.lrcore.velocity.managers.BaseMessage;

public final class CreateServers {
  private CreateServers() {}

  public static CommandNode<CommandSource> node(BasePlugin plugin) {
    return Nodes.literal("createservers").permission("langrong.core.createservers")
      .executes((sender, args) -> {
        if (args.isEmpty())
          return;
        plugin.proxy.getScheduler().buildTask(plugin, () -> {
          for (String arg : args) {
            String id = CoreUtils.lower(arg);
            BaseMessage.send(plugin, sender, CoreRDBMS.createServer(id) ? "sender.message.server_created" : "sender.message.server_exists", BaseMessage.serverResolver(new CoreServer<>(plugin.proxy.getServer(id).orElse(null), id)));
          }
        }).schedule();
      });
  }
}
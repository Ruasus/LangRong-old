package me.ruasus.lrcore.velocity.commands.lrcorevelocity.deleteservers;

import com.velocitypowered.api.command.CommandSource;

import me.ruasus.lrcore.common.classes.CoreServer;
import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.common.managers.CoreRDBMS;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.Nodes;
import me.ruasus.lrcore.velocity.managers.BaseCache;
import me.ruasus.lrcore.velocity.managers.BaseMessage;

public final class DeleteServers {
  private DeleteServers() {}

  public static CommandNode<CommandSource> node(BasePlugin plugin) {
    return Nodes.literal("deleteservers").permission("langrong.core.deleteservers")
      .then(Nodes.argument((sender, partial) -> BaseCache.serverIds())
        .executes((sender, args) -> {
          if (args.isEmpty())
            return;
          plugin.proxy.getScheduler().buildTask(plugin, () -> {
            for (String arg : args) {
              String id = CoreUtils.lower(arg);
              boolean deleted = CoreRDBMS.deleteServer(id);
              if (deleted)
                BaseCache.updateServer(id);
              BaseMessage.send(plugin, sender, deleted ? "sender.message.server_deleted" : "sender.message.server_not_found", BaseMessage.serverResolver(new CoreServer<>(plugin.proxy.getServer(id).orElse(null), id)));
            }
          }).schedule();
        })
      );
  }
}
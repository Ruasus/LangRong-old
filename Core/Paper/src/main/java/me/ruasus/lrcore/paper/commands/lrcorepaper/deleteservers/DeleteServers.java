package me.ruasus.lrcore.paper.commands.lrcorepaper.deleteservers;

import java.util.List;

import org.bukkit.command.CommandSender;

import me.ruasus.lrcore.common.classes.CoreServer;
import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.common.managers.CoreRDBMS;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public final class DeleteServers {
  private DeleteServers() {}

  public static CommandNode<CommandSender> node(BasePlugin plugin) {
    return Nodes.literal("deleteservers").permission("langrong.core.deleteservers")
      .then(Nodes.argument((sender, partial) -> List.of(BaseCache.server.getId()))
        .executes((sender, args) -> {
          if (args.isEmpty())
            return;
          plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
            for (String arg : args) {
              String id = CoreUtils.lower(arg);
              boolean deleted = CoreRDBMS.deleteServer(id);
              if (deleted)
                BaseCache.updateServer(id);
              BaseMessage.send(plugin, sender, deleted ? "sender.message.server_deleted" : "sender.message.server_not_found", BaseMessage.serverResolver(new CoreServer<>(null, id)));
            }
          });
        })
      );
  }
}
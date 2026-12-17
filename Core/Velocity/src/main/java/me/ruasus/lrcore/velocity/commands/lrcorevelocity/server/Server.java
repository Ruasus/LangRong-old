package me.ruasus.lrcore.velocity.commands.lrcorevelocity.server;

import com.velocitypowered.api.command.CommandSource;

import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.Nodes;
import me.ruasus.lrcore.velocity.commands.lrcorevelocity.server.arg.meta.Meta;
import me.ruasus.lrcore.velocity.managers.BaseCache;

public final class Server {
  private Server() {}

  public static CommandNode<CommandSource> node(BasePlugin plugin) {
    return Nodes.literal("server").permission("langrong.core.server")
      .then(Nodes.argument((sender, partial) -> BaseCache.serverIds())
        .then(Meta.node(plugin)));
  }
}
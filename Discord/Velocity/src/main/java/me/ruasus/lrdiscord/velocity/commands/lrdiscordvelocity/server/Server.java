package me.ruasus.lrdiscord.velocity.commands.lrdiscordvelocity.server;

import com.velocitypowered.api.command.CommandSource;

import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.Nodes;
import me.ruasus.lrcore.velocity.managers.BaseCache;
import me.ruasus.lrdiscord.velocity.commands.lrdiscordvelocity.server.arg.meta.Meta;

public final class Server {
  private Server() {}

  public static CommandNode<CommandSource> node(BasePlugin plugin) {
    return Nodes.literal("server").permission("langrong.discord.server")
      .then(Nodes.argument((sender, partial) -> BaseCache.serverIds())
        .then(Meta.node(plugin)));
  }
}
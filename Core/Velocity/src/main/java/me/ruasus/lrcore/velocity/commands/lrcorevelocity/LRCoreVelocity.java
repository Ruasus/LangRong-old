package me.ruasus.lrcore.velocity.commands.lrcorevelocity;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.BaseCommand;
import me.ruasus.lrcore.velocity.commands.Nodes;
import me.ruasus.lrcore.velocity.commands.lrcorevelocity.createservers.CreateServers;
import me.ruasus.lrcore.velocity.commands.lrcorevelocity.deleteservers.DeleteServers;
import me.ruasus.lrcore.velocity.commands.lrcorevelocity.server.Server;

public class LRCoreVelocity extends BaseCommand {
  public LRCoreVelocity(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrcorevelocity").permission("langrong.core.lrcorevelocity")
      .then(Nodes.reload(plugin, "core"))
      .then(CreateServers.node(plugin))
      .then(DeleteServers.node(plugin))
      .then(Server.node(plugin)));
  }
}
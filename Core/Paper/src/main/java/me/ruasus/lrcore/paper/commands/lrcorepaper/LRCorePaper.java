package me.ruasus.lrcore.paper.commands.lrcorepaper;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.BaseCommand;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrcore.paper.commands.lrcorepaper.arg.meta.Meta;
import me.ruasus.lrcore.paper.commands.lrcorepaper.createservers.CreateServers;
import me.ruasus.lrcore.paper.commands.lrcorepaper.deleteservers.DeleteServers;

public class LRCorePaper extends BaseCommand {
  public LRCorePaper(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrcorepaper").permission("langrong.core.lrcorepaper")
      .then(Nodes.reload(plugin, "core"))
      .then(CreateServers.node(plugin))
      .then(DeleteServers.node(plugin))
      .then(Meta.node(plugin)));
  }
}
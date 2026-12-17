package me.ruasus.lrhub.paper.commands.lrhubpaper;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.BaseCommand;
import me.ruasus.lrcore.paper.commands.Nodes;

public class LRHubPaper extends BaseCommand {
  public LRHubPaper(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrhubpaper").permission("langrong.hub.lrhubpaper")
      .then(Nodes.reload(plugin, "hub")));
  }
}
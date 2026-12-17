package me.ruasus.lrvanish.paper.commands.lrvanishpaper;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.BaseCommand;
import me.ruasus.lrcore.paper.commands.Nodes;

public class LRVanishPaper extends BaseCommand {
  public LRVanishPaper(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrvanishpaper").permission("langrong.vanish.lrvanishpaper")
      .then(Nodes.reload(plugin, "vanish")));
  }
}
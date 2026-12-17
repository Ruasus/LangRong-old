package me.ruasus.lrcustom.paper.commands.lrcustompaper;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.BaseCommand;
import me.ruasus.lrcore.paper.commands.Nodes;

public class LRCustomPaper extends BaseCommand {
  public LRCustomPaper(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrcustompaper").permission("langrong.custom.lrcustompaper")
      .then(Nodes.reload(plugin, "custom")));
  }
}
package me.ruasus.lrshield.paper.commands.lrshieldpaper;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.BaseCommand;
import me.ruasus.lrcore.paper.commands.Nodes;

public class LRShieldPaper extends BaseCommand {
  public LRShieldPaper(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrshieldpaper").permission("langrong.shield.lrshieldpaper")
      .then(Nodes.reload(plugin, "shield")));
  }
}
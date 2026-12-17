package me.ruasus.lrauth.paper.commands.lrauthpaper;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.BaseCommand;
import me.ruasus.lrcore.paper.commands.Nodes;

public class LRAuthPaper extends BaseCommand {
  public LRAuthPaper(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrauthpaper").permission("langrong.auth.lrauthpaper")
      .then(Nodes.reload(plugin, "auth")));
  }
}
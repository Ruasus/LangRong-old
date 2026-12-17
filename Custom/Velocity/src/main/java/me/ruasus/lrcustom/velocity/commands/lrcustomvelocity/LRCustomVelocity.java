package me.ruasus.lrcustom.velocity.commands.lrcustomvelocity;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.BaseCommand;
import me.ruasus.lrcore.velocity.commands.Nodes;

public class LRCustomVelocity extends BaseCommand {
  public LRCustomVelocity(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrcustomvelocity").permission("langrong.custom.lrcustomvelocity")
      .then(Nodes.reload(plugin, "custom")));
  }
}
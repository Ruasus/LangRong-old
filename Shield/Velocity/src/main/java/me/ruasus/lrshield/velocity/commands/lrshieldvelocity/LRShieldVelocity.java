package me.ruasus.lrshield.velocity.commands.lrshieldvelocity;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.BaseCommand;
import me.ruasus.lrcore.velocity.commands.Nodes;

public class LRShieldVelocity extends BaseCommand {
  public LRShieldVelocity(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrshieldvelocity").permission("langrong.shield.lrshieldvelocity")
      .then(Nodes.reload(plugin, "shield")));
  }
}
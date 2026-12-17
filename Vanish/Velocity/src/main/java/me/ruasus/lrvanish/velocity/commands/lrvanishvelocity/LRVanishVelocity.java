package me.ruasus.lrvanish.velocity.commands.lrvanishvelocity;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.BaseCommand;
import me.ruasus.lrcore.velocity.commands.Nodes;

public class LRVanishVelocity extends BaseCommand {
  public LRVanishVelocity(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrvanishvelocity").permission("langrong.vanish.lrvanishvelocity")
      .then(Nodes.reload(plugin, "vanish")));
  }
}
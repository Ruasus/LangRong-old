package me.ruasus.lrauth.velocity.commands.lrauthvelocity;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.BaseCommand;
import me.ruasus.lrcore.velocity.commands.Nodes;

public class LRAuthVelocity extends BaseCommand {
  public LRAuthVelocity(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrauthvelocity").permission("langrong.auth.lrauthvelocity")
      .then(Nodes.reload(plugin, "auth")));
  }
}
package me.ruasus.lrdiscord.velocity.commands.lrdiscordvelocity;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.BaseCommand;
import me.ruasus.lrcore.velocity.commands.Nodes;
import me.ruasus.lrdiscord.velocity.commands.lrdiscordvelocity.server.Server;

public class LRDiscordVelocity extends BaseCommand {
  public LRDiscordVelocity(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrdiscordvelocity").permission("langrong.discord.lrdiscordvelocity")
      .then(Nodes.reload(plugin, "discord"))
      .then(Server.node(plugin)));
  }
}
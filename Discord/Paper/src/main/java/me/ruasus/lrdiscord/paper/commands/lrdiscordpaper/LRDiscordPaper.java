package me.ruasus.lrdiscord.paper.commands.lrdiscordpaper;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.BaseCommand;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrdiscord.paper.commands.lrdiscordpaper.arg.meta.Meta;

public class LRDiscordPaper extends BaseCommand {
  public LRDiscordPaper(BasePlugin plugin) {
    super(plugin, Nodes.literal("lrdiscordpaper").permission("langrong.discord.lrdiscordpaper")
      .then(Nodes.reload(plugin, "discord"))
      .then(Meta.node(plugin)));
  }
}
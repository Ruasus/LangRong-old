package me.ruasus.lrcore.paper.commands.lrcorepaper.arg.meta.setdisplay;

import org.bukkit.command.CommandSender;

import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseMessage;
import me.ruasus.lrcore.paper.managers.BaseRDBMS;

public final class SetDisplay {
  private SetDisplay() {}

  public static CommandNode<CommandSender> node(BasePlugin plugin) {
    return Nodes.literal("setdisplay")
      .executes((sender, args) -> {
        if (args.isEmpty())
          return;
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
          boolean updated = BaseRDBMS.setDisplay(String.join(" ", args));
          if (updated)
            BaseCache.updateServer(BaseCache.server.getId());
          BaseMessage.send(plugin, sender, updated ? "sender.message.server_display_set" : "sender.message.server_not_found", BaseMessage.serverResolver(BaseCache.server));
        });
      });
  }
}
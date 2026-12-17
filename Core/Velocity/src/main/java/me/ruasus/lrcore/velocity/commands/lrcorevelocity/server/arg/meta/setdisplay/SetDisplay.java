package me.ruasus.lrcore.velocity.commands.lrcorevelocity.server.arg.meta.setdisplay;

import com.velocitypowered.api.command.CommandSource;

import me.ruasus.lrcore.common.classes.CoreServer;
import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.Nodes;
import me.ruasus.lrcore.velocity.managers.BaseCache;
import me.ruasus.lrcore.velocity.managers.BaseMessage;
import me.ruasus.lrcore.velocity.managers.BaseRDBMS;

public final class SetDisplay {
  private SetDisplay() {}

  public static CommandNode<CommandSource> node(BasePlugin plugin) {
    return Nodes.literal("setdisplay")
      .executes((sender, args) -> {
        if (args.size() < 2)
          return;
        String id = args.get(0);
        CoreServer<?, ?> server = new CoreServer<>(plugin.proxy.getServer(id).orElse(null), id);
        String display = String.join(" ", args.subList(1, args.size()));
        server.setDisplay(display);
        plugin.proxy.getScheduler().buildTask(plugin, () -> {
          boolean updated = BaseRDBMS.setDisplay(server.getId(), display);
          if (updated)
            BaseCache.updateServer(server.getId());
          BaseMessage.send(plugin, sender, updated ? "sender.message.server_display_set" : "sender.message.server_not_found", BaseMessage.serverResolver(server));
        }).schedule();
      });
  }
}
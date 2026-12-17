package me.ruasus.lrdiscord.paper.commands.lrdiscordpaper.arg.meta.setconsolewebhook;

import org.bukkit.command.CommandSender;

import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseMessage;
import me.ruasus.lrdiscord.common.utils.DiscordUtils;
import me.ruasus.lrdiscord.paper.managers.ManagerRDBMS;

public final class SetConsoleWebhook {
  private SetConsoleWebhook() {}

  public static CommandNode<CommandSender> node(BasePlugin plugin) {
    return Nodes.literal("setconsolewebhook")
      .executes((sender, args) -> {
        if (args.size() != 1)
          return;
        String webhook = DiscordUtils.parseWebhook(args.get(0));
        if (webhook == null) {
          BaseMessage.send(plugin, sender, "sender.message.webhook_invalid", BaseMessage.serverResolver(BaseCache.server));
          return;
        }
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
          boolean updated = ManagerRDBMS.setConsoleWebhook(webhook);
          if (updated)
            BaseCache.updateServer(BaseCache.server.getId());
          BaseMessage.send(plugin, sender, updated ? "sender.message.server_console_webhook_set" : "sender.message.server_not_found", BaseMessage.serverResolver(BaseCache.server));
        });
      });
  }
}
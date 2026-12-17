package me.ruasus.lrdiscord.paper.commands.lrdiscordpaper.arg.meta.setchatwebhook;

import org.bukkit.command.CommandSender;

import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseMessage;
import me.ruasus.lrdiscord.common.utils.DiscordUtils;
import me.ruasus.lrdiscord.paper.managers.ManagerRDBMS;

public final class SetChatWebhook {
  private SetChatWebhook() {}

  public static CommandNode<CommandSender> node(BasePlugin plugin) {
    return Nodes.literal("setchatwebhook")
      .executes((sender, args) -> {
        if (args.size() != 1)
          return;
        String webhook = DiscordUtils.parseWebhook(args.get(0));
        if (webhook == null) {
          BaseMessage.send(plugin, sender, "sender.message.webhook_invalid", BaseMessage.serverResolver(BaseCache.server));
          return;
        }
        plugin.getServer().getScheduler().runTaskAsynchronously(plugin, () -> {
          boolean updated = ManagerRDBMS.setChatWebhook(webhook);
          if (updated)
            BaseCache.updateServer(BaseCache.server.getId());
          BaseMessage.send(plugin, sender, updated ? "sender.message.server_chat_webhook_set" : "sender.message.server_not_found", BaseMessage.serverResolver(BaseCache.server));
        });
      });
  }
}
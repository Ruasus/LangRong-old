package me.ruasus.lrdiscord.velocity.commands.lrdiscordvelocity.server.arg.meta.setconsolewebhook;

import com.velocitypowered.api.command.CommandSource;

import me.ruasus.lrcore.common.classes.CoreServer;
import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.commands.Nodes;
import me.ruasus.lrcore.velocity.managers.BaseCache;
import me.ruasus.lrcore.velocity.managers.BaseMessage;
import me.ruasus.lrdiscord.common.utils.DiscordUtils;
import me.ruasus.lrdiscord.velocity.managers.ManagerRDBMS;

public final class SetConsoleWebhook {
  private SetConsoleWebhook() {}

  public static CommandNode<CommandSource> node(BasePlugin plugin) {
    return Nodes.literal("setconsolewebhook")
      .executes((sender, args) -> {
        if (args.size() != 2)
          return;
        String id = args.get(0);
        CoreServer<?, ?> server = new CoreServer<>(plugin.proxy.getServer(id).orElse(null), id);
        String webhook = DiscordUtils.parseWebhook(args.get(1));
        if (webhook == null) {
          BaseMessage.send(plugin, sender, "sender.message.webhook_invalid", BaseMessage.serverResolver(server));
          return;
        }
        plugin.proxy.getScheduler().buildTask(plugin, () -> {
          boolean updated = ManagerRDBMS.setConsoleWebhook(server.getId(), webhook);
          if (updated)
            BaseCache.updateServer(server.getId());
          BaseMessage.send(plugin, sender, updated ? "sender.message.server_console_webhook_set" : "sender.message.server_not_found", BaseMessage.serverResolver(server));
        }).schedule();
      });
  }
}
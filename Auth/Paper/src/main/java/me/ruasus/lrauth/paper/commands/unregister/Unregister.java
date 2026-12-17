package me.ruasus.lrauth.paper.commands.unregister;

import org.bukkit.entity.Player;

import me.ruasus.lrauth.paper.managers.CacheManager;
import me.ruasus.lrauth.paper.tasks.UnregisterTask;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.commands.BaseCommand;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public class Unregister extends BaseCommand {
  public Unregister(BasePlugin plugin) {
    super(plugin, Nodes.literal("unregister").permission("langrong.auth.unregister")
      .then(Nodes.argument((sender, partial) -> CacheManager.getNames(CoreUtils.lower(partial))))
      .executes((sender, args) -> {
        if (args.size() > 1) {
          BaseMessage.send(plugin, sender, "sender.message.unregister_syntax");
          return;
        }
        String name = args.size() == 1 ? args.get(0) : (sender instanceof Player player ? player.getName() : null);
        if (name == null) {
          BaseMessage.send(plugin, sender, "sender.message.player_only");
          return;
        }
        UnregisterTask.run(plugin, sender, name);
      })
    );
  }
}
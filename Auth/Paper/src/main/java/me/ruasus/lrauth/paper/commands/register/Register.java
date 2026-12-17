package me.ruasus.lrauth.paper.commands.register;

import org.bukkit.entity.Player;

import me.ruasus.lrauth.paper.classes.PaperPlayerData;
import me.ruasus.lrauth.paper.tasks.RegisterTask;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.commands.BaseCommand;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public class Register extends BaseCommand {
  public Register(BasePlugin plugin) {
    super(plugin, Nodes.literal("register").permission("langrong.auth.register")
      .executes((sender, args) -> {
        if (!(sender instanceof Player player)) {
          BaseMessage.send(plugin, sender, "sender.message.player_only");
          return;
        }
        if (args.size() != 2) {
          BaseMessage.send(plugin, player, "sender.message.register_syntax");
          return;
        }
        if (!args.get(0).equals(args.get(1))) {
          BaseMessage.send(plugin, player, "sender.message.register_mismatch");
          return;
        }
        BasePlayer lp = BaseCache.getPlayer(player.getUniqueId());
        PaperPlayerData lpe = lp.extra(PaperPlayerData.class, PaperPlayerData::new);
        if (lpe.password != null) {
          BaseMessage.send(plugin, player, "sender.message.register_already");
          return;
        }
        if (!lpe.busy.compareAndSet(false, true)) {
          BaseMessage.send(plugin, player, "sender.message.busy");
          return;
        }
        RegisterTask.run(plugin, player, lp, args.get(0));
      })
    );
  }
}
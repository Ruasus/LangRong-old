package me.ruasus.lrauth.paper.commands.login;

import org.bukkit.entity.Player;

import me.ruasus.lrauth.paper.classes.PaperPlayerData;
import me.ruasus.lrauth.paper.tasks.LoginTask;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.commands.BaseCommand;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public class Login extends BaseCommand {
  public Login(BasePlugin plugin) {
    super(plugin, Nodes.literal("login").permission("langrong.auth.login")
      .executes((sender, args) -> {
        if (!(sender instanceof Player player)) {
          BaseMessage.send(plugin, sender, "sender.message.player_only");
          return;
        }
        if (args.size() != 1) {
          BaseMessage.send(plugin, player, "sender.message.login_syntax");
          return;
        }
        BasePlayer lp = BaseCache.getPlayer(player);
        PaperPlayerData lpe = lp.extra(PaperPlayerData.class, PaperPlayerData::new);
        if (lp.authed()) {
          BaseMessage.send(plugin, player, "sender.message.login_already");
          return;
        }
        if (lpe.password == null) {
          BaseMessage.send(plugin, player, "sender.message.login_not_registered");
          return;
        }
        if (!lpe.busy.compareAndSet(false, true)) {
          BaseMessage.send(plugin, player, "sender.message.busy");
          return;
        }
        LoginTask.run(plugin, player, lp, lpe, args.get(0));
      })
    );
  }
}
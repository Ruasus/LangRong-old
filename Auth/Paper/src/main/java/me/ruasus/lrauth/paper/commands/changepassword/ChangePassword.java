package me.ruasus.lrauth.paper.commands.changepassword;

import org.bukkit.entity.Player;

import me.ruasus.lrauth.paper.classes.PaperPlayerData;
import me.ruasus.lrauth.paper.tasks.PasswordChangeTask;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.commands.BaseCommand;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public class ChangePassword extends BaseCommand {
  public ChangePassword(BasePlugin plugin) {
    super(plugin, Nodes.literal("changepassword").permission("langrong.auth.changepassword")
      .executes((sender, args) -> {
        if (!(sender instanceof Player player)) {
          BaseMessage.send(plugin, sender, "sender.message.player_only");
          return;
        }
        if (args.size() != 2) {
          BaseMessage.send(plugin, player, "sender.message.change_password_syntax");
          return;
        }
        BasePlayer lp = BaseCache.getPlayer(player.getUniqueId());
        PaperPlayerData lpe = lp.extra(PaperPlayerData.class, PaperPlayerData::new);
        if (lpe.password == null) {
          BaseMessage.send(plugin, player, "sender.message.login_not_registered");
          return;
        }
        if (!lpe.busy.compareAndSet(false, true)) {
          BaseMessage.send(plugin, player, "sender.message.busy");
          return;
        }
        PasswordChangeTask.run(plugin, player, lp, args.get(0), args.get(1));
      })
    );
  }
}
package me.ruasus.lrauth.paper.commands.logout;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import me.ruasus.lrauth.paper.managers.UtilsManager;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.commands.BaseCommand;
import me.ruasus.lrcore.paper.commands.Nodes;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public class Logout extends BaseCommand {
  public Logout(BasePlugin plugin) {
    super(plugin, Nodes.literal("logout").permission("langrong.auth.logout")
      .then(Nodes.argument((sender, partial) -> Bukkit.getOnlinePlayers().stream().map(Player::getName).toList()))
      .executes((sender, args) -> {
        if (args.size() > 1) {
          BaseMessage.send(plugin, sender, "sender.message.logout_syntax");
          return;
        }
        String name = args.size() == 1 ? args.get(0) : (sender instanceof Player player ? player.getName() : null);
        if (name == null) {
          BaseMessage.send(plugin, sender, "sender.message.player_only");
          return;
        }
        Player target = Bukkit.getPlayer(name);
        if (target == null) {
          BaseMessage.send(plugin, sender, "sender.message.player_not_online", Placeholder.unparsed("target_name", name));
          return;
        }
        BasePlayer lp = BaseCache.getPlayer(target);
        if (!lp.authed()) {
          BaseMessage.send(plugin, sender, "sender.message.logout_not_auth", BaseMessage.audienceResolver(lp, "target"));
          return;
        }
        UtilsManager.authChange(plugin, target, lp, false);
        BaseMessage.send(plugin, sender, "sender.message.logout_success");
      })
    );
  }
}
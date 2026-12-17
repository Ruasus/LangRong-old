package me.ruasus.lrvanish.velocity.commands.vanish;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import com.velocitypowered.api.command.CommandSource;
import com.velocitypowered.api.proxy.Player;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.commands.CommandNode;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcore.velocity.commands.BaseCommand;
import me.ruasus.lrcore.velocity.commands.Nodes;
import me.ruasus.lrcore.velocity.managers.BaseCache;
import me.ruasus.lrcore.velocity.managers.BaseMessage;
import me.ruasus.lrvanish.api.events.players.LRPlayerVanishChangedEvent;
import me.ruasus.lrvanish.common.api.enums.VanishPacket;
import me.ruasus.lrvanish.common.events.players.BaseLRPlayerVanishChangedEvent;
import me.ruasus.lrvanish.velocity.managers.CacheManager;
import me.ruasus.lrvanish.velocity.tasks.VanishTask;

public class Vanish extends BaseCommand {
  private static final List<String> modes = List.of("on", "off", "toggle");
  private static final String broadcastFlag = "--broadcast";

  public Vanish(BasePlugin plugin) {
    super(plugin, node(plugin));
  }

  public static CommandNode<CommandSource> node(BasePlugin plugin) {
    CommandNode<CommandSource> players = Nodes.argument((sender, partial) -> {
      List<String> options = new ArrayList<>(plugin.proxy.getAllPlayers().stream().map(Player::getUsername).toList());
      options.add(broadcastFlag);
      return options;
    });
    CommandNode<CommandSource> root = Nodes.literal("vanish").permission("langrong.vanish.vanish")
      .then(players)
      .executes((sender, args) -> {
        boolean broadcast = !args.isEmpty() && args.get(args.size() - 1).equalsIgnoreCase(broadcastFlag);
        int end = broadcast ? args.size() - 1 : args.size();
        String mode = "toggle";
        int start = 0;
        if (end > 0 && plugin.proxy.getPlayer(args.get(0)).isEmpty() && modes.contains(CoreUtils.lower(args.get(0)))) {
          mode = CoreUtils.lower(args.get(0));
          start = 1;
        }
        Set<Player> targets = new LinkedHashSet<>();
        for (int i = start; i < end; i++) {
          Optional<Player> found = plugin.proxy.getPlayer(args.get(i));
          if (found.isEmpty()) {
            BaseMessage.send(plugin, sender, "sender.message.player_not_found", Placeholder.unparsed("target_name", args.get(i)));
            return;
          }
          targets.add(found.get());
        }
        if (targets.isEmpty()) {
          if (!(sender instanceof Player player)) {
            BaseMessage.send(plugin, sender, "sender.message.player_only");
            return;
          }
          targets.add(player);
        }
        for (Player target : targets)
          apply(plugin, sender, target, mode, broadcast);
      });
    for (String mode : modes)
      root.then(Nodes.literal(mode).then(players));
    return root;
  }

  private static void apply(BasePlugin plugin, CommandSource sender, Player target, String mode, boolean broadcast) {
    BasePlayer lp = BaseCache.getPlayer(target);
    boolean current = lp.vanished() == Boolean.TRUE;
    boolean vanish = switch (mode) {
      case "on" -> true;
      case "off" -> false;
      default -> !current;
    };
    TagResolver name = BaseMessage.audienceResolver(lp, "target");
    if (vanish == current) {
      BaseMessage.send(plugin, sender, vanish ? "sender.message.already_vanished" : "sender.message.already_reappeared", name);
      return;
    }
    UUID uuid = target.getUniqueId();
    lp.setVanish(vanish);
    CacheManager.putVanished(uuid, vanish);
    VanishTask.run(plugin, uuid, vanish);
    plugin.send(target, VanishPacket.SYNC, vanish);
    CoreUtils.post(LRPlayerVanishChangedEvent.class, () -> new BaseLRPlayerVanishChangedEvent(lp, broadcast, LRPlayerVanishChangedEvent.Cause.COMMAND));
    if (target.equals(sender)) {
      BaseMessage.sendServer(plugin, sender, target, true, vanish ? "sender.message.vanish" : "sender.message.reappear", name);
      return;
    }
    BaseMessage.sendServer(plugin, sender, target, true, vanish ? "sender.message.force_vanished" : "sender.message.force_reappeared", name);
    BaseMessage.send(plugin, sender, vanish ? "sender.message.vanish" : "sender.message.reappear", name);
  }
}
package me.ruasus.lrshield.velocity.listeners;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.command.CommandExecuteEvent;
import com.velocitypowered.api.event.command.PlayerAvailableCommandsEvent;
import com.velocitypowered.api.event.player.TabCompleteEvent;
import com.velocitypowered.api.proxy.Player;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcore.velocity.listeners.BaseListener;
import me.ruasus.lrcore.velocity.managers.BaseCache;
import me.ruasus.lrshield.velocity.managers.CacheManager;

public class MainListener extends BaseListener {
  public MainListener(BasePlugin plugin) {
    super(plugin);
  }

  private boolean isAllowed(Player player, String cmd) {
    BasePlayer lp = BaseCache.getPlayer(player);
    if (lp == null || !lp.authed())
      return CacheManager.authCommand.test(cmd);
    if (player.hasPermission("langrong.*"))
      return true;
    return player.getCurrentServer().map(srv -> {
      String server = srv.getServerInfo().getName();
      Set<String> groups = CacheManager.globalKeys().stream().filter(group -> player.hasPermission("langrong.group." + group)).collect(Collectors.toCollection(HashSet::new));
      groups.add("default");
      for (String group : groups) {
        if (matchAny(CacheManager.global(group), cmd))
          return true;
        if (matchAny(CacheManager.server(group, server), cmd))
          return true;
      }
      return false;
    }).orElse(false);
  }

  private boolean matchAny(List<String> patterns, String cmd) {
    for (String pattern : patterns) {
      boolean wildcard = pattern.endsWith(" *");
      String prefix = wildcard ? pattern.substring(0, pattern.length() - 2) : pattern;
      if (cmd.equals(prefix) || (wildcard && cmd.startsWith(prefix + " ")))
        return true;
    }
    return false;
  }

  @Subscribe(priority = Short.MAX_VALUE)
  public void onCommandExecute(CommandExecuteEvent event) {
    if (event.getCommandSource() instanceof Player player && !isAllowed(player, event.getCommand()))
      event.setResult(CommandExecuteEvent.CommandResult.denied());
  }

  @Subscribe(priority = Short.MIN_VALUE)
  public void onPlayerAvailableCommands(PlayerAvailableCommandsEvent event) {
    Player player = event.getPlayer();
    if (!player.getCurrentServer().isEmpty())
      event.getRootNode().getChildren().removeIf(node -> !isAllowed(player, node.getName()));
  }

  @Subscribe(priority = Short.MAX_VALUE)
  public void onTabComplete(TabCompleteEvent event) {
    String msg = event.getPartialMessage();
    if (msg.startsWith("/") && !isAllowed(event.getPlayer(), msg.substring(1)))
      event.getSuggestions().clear();
  }
}
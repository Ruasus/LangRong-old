package me.ruasus.lrcustom.velocity.tasks;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.player.TabListEntry;
import com.velocitypowered.api.scheduler.ScheduledTask;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import org.slf4j.event.Level;

import me.ruasus.lrcore.common.managers.CoreMessage;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcore.velocity.classes.BaseServer;
import me.ruasus.lrcore.velocity.managers.BaseCache;
import me.ruasus.lrcore.velocity.managers.BaseMessage;
import me.ruasus.lrcustom.velocity.managers.CacheManager;

public class TablistTask {
  private static volatile ScheduledTask task;

  private static boolean unauth(BasePlayer lp) {
    return lp == null || !lp.authed();
  }

  private static TagResolver placeholders(BasePlayer lp) {
    TagResolver player = CoreMessage.audienceResolver(lp, "lr_player");
    BaseServer server = lp.getNewServer();
    if (server == null)
      return player;
    return TagResolver.resolver(player, CoreMessage.serverResolver(server));
  }

  public static void cancel() {
    ScheduledTask current = task;
    task = null;
    if (current != null)
      current.cancel();
  }

  public static void reload(BasePlugin plugin) {
    cancel();
    CacheManager.Tablist tablist = CacheManager.tablist;
    if (!tablist.enabled())
      return;
    task = plugin.proxy.getScheduler().buildTask(plugin, () -> refresh(plugin, tablist)).repeat(tablist.interval(), TimeUnit.SECONDS).schedule();
  }

  public static void refresh(BasePlugin plugin, CacheManager.Tablist tablist) {
    try {
      Map<String, Component> contents = new HashMap<>();
      for (Player viewer : plugin.proxy.getAllPlayers()) {
        BasePlayer viewerLp = BaseCache.getPlayer(viewer);
        boolean blind = unauth(viewerLp);
        boolean staff = viewer.hasPermission("langrong.*");
        CacheManager.Profile profile = CacheManager.profile(tablist, viewer);
        if (blind) {
          viewer.clearPlayerListHeaderAndFooter();
        } else {
          TagResolver viewerTags = placeholders(viewerLp);
          viewer.sendPlayerListHeaderAndFooter(
            BaseMessage.parse(profile.header(), viewerTags).orElse(Component.empty()),
            BaseMessage.parse(profile.footer(), viewerTags).orElse(Component.empty())
          );
        }
        for (TabListEntry entry : viewer.getTabList().getEntries()) {
          Player target = plugin.proxy.getPlayer(entry.getProfile().getId()).orElse(null);
          if (target == null)
            continue;
          BasePlayer lp = BaseCache.getPlayer(target);
          boolean hidden = blind || lp == null || !staff && (unauth(lp) || lp.vanished() == Boolean.TRUE);
          entry.setListed(!hidden);
          if (hidden)
            continue;
          entry.setDisplayName(contents.computeIfAbsent(
            profile.name() + "/" + target.getUniqueId(),
            key -> BaseMessage.parse(profile.content(), placeholders(lp)).orElse(Component.empty())
          ));
        }
      }
    } catch (Exception e) {
      BaseMessage.log(plugin, Level.ERROR, "Failed to refresh tablist:", e);
    }
  }
}
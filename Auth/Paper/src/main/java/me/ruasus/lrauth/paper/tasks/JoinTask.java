package me.ruasus.lrauth.paper.tasks;

import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitScheduler;

import me.ruasus.lrauth.paper.classes.PaperPlayerData;
import me.ruasus.lrauth.paper.managers.CacheManager;
import me.ruasus.lrauth.paper.managers.RDBMSManager;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public class JoinTask {
  private static void pend(BasePlugin plugin, Player player, PaperPlayerData lpe, boolean registered) {
    RequestTask.cancel(lpe.pending);
    lpe.pending = RequestTask.run(plugin, player, registered);
  }

  public static void run(BasePlugin plugin, Player player, BasePlayer lp, boolean request) {
    PaperPlayerData lpe = lp.extra(PaperPlayerData.class, PaperPlayerData::new);
    UUID uuid = lp.getSession().getUniqueId();
    Optional<String> cached = CacheManager.getPassword(uuid);
    if (cached != null) {
      cached.ifPresent(password -> lpe.password = password);
      if (request)
        pend(plugin, player, lpe, cached.isPresent());
      return;
    }
    BukkitScheduler scheduler = Bukkit.getScheduler();
    CompletableFuture.supplyAsync(
      () -> RDBMSManager.getPassword(uuid),
      runnable -> scheduler.runTaskAsynchronously(plugin, runnable)
    ).whenCompleteAsync(
      (password, error) -> {
        if (!player.isOnline())
          return;
        boolean ask = request && !lp.authed();
        if (error != null) {
          BaseMessage.log(plugin, Level.SEVERE, "Failed to load password: ", player.getName(), error);
          if (ask)
            BaseMessage.kick(plugin, player, "sender.message.database_load_error");
          return;
        }
        if (password != null)
          lpe.password = password;
        if (ask)
          pend(plugin, player, lpe, password != null);
      }, runnable -> scheduler.runTask(plugin, runnable)
    );
  }
}
package me.ruasus.lrauth.paper.tasks;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitScheduler;

import me.ruasus.lrauth.paper.classes.PaperPlayerData;
import me.ruasus.lrauth.paper.managers.CacheManager;
import me.ruasus.lrauth.paper.managers.UtilsManager;
import me.ruasus.lrauth.paper.managers.RDBMSManager;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public class RegisterTask {
  private record Result(boolean registered, String stored) {}

  public static void run(BasePlugin plugin, Player player, BasePlayer lp, String password) {
    BukkitScheduler scheduler = Bukkit.getScheduler();
    UUID uuid = lp.getSession().getUniqueId();
    PaperPlayerData lpe = lp.extra(PaperPlayerData.class, PaperPlayerData::new);
    CompletableFuture.supplyAsync(() -> {
      String hashed = UtilsManager.hash(plugin, password);
      if (RDBMSManager.register(uuid, hashed))
        return new Result(true, hashed);
      return new Result(false, RDBMSManager.getPassword(uuid));
    }, runnable -> scheduler.runTaskAsynchronously(plugin, runnable)).whenCompleteAsync(
      (result, error) -> {
        lpe.busy.set(false);
        if (error != null) {
          BaseMessage.log(plugin, Level.SEVERE, "Failed to register: ", player.getName(), error);
          if (player.isOnline())
            BaseMessage.send(plugin, player, "sender.message.database_error");
          return;
        }
        String stored = result.stored();
        CacheManager.putPassword(uuid, stored);
        if (!player.isOnline())
          return;
        lpe.password = stored;
        if (!result.registered()) {
          BaseMessage.send(plugin, player, "sender.message.register_already");
          return;
        }
        UtilsManager.loggedIn(plugin, player, lp, "register_success");
      }, runnable -> scheduler.runTask(plugin, runnable)
    );
  }
}
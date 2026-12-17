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

public class PasswordChangeTask {
  private record Result(boolean verified, String hashed) {}

  public static void run(BasePlugin plugin, Player player, BasePlayer lp, String oldPassword, String newPassword) {
    BukkitScheduler scheduler = Bukkit.getScheduler();
    UUID uuid = lp.getSession().getUniqueId();
    PaperPlayerData lpe = lp.extra(PaperPlayerData.class, PaperPlayerData::new);
    CompletableFuture.supplyAsync(() -> {
      if (!UtilsManager.verify(plugin, oldPassword, lpe.password))
        return new Result(false, null);
      String hashed = UtilsManager.hash(plugin, newPassword);
      RDBMSManager.changePassword(uuid, hashed);
      return new Result(true, hashed);
    }, runnable -> scheduler.runTaskAsynchronously(plugin, runnable)).whenCompleteAsync(
      (result, error) -> {
        lpe.busy.set(false);
        if (error != null) {
          BaseMessage.log(plugin, Level.SEVERE, "Failed to change password: ", player.getName(), error);
          if (player.isOnline())
            BaseMessage.send(plugin, player, "sender.message.database_error");
          return;
        }
        if (!result.verified()) {
          if (player.isOnline())
            BaseMessage.send(plugin, player, "sender.message.change_password_wrong_old");
          return;
        }
        String hashed = result.hashed();
        CacheManager.putPassword(uuid, hashed);
        if (!player.isOnline())
          return;
        lpe.password = hashed;
        BaseMessage.send(plugin, player, "sender.message.change_password_success");
      }, runnable -> scheduler.runTask(plugin, runnable)
    );
  }
}
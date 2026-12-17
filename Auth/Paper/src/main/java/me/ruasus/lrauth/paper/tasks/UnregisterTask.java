package me.ruasus.lrauth.paper.tasks;

import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.logging.Level;

import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.Bukkit;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitScheduler;

import me.ruasus.lrauth.paper.classes.PaperPlayerData;
import me.ruasus.lrauth.paper.managers.CacheManager;
import me.ruasus.lrauth.paper.managers.UtilsManager;
import me.ruasus.lrauth.paper.managers.RDBMSManager;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public class UnregisterTask {
  private record Result(UUID uuid, boolean existed) {}

  public static void run(BasePlugin plugin, CommandSender sender, String name) {
    BukkitScheduler scheduler = Bukkit.getScheduler();
    CompletableFuture.supplyAsync(() -> {
      OfflinePlayer target = Bukkit.getOfflinePlayer(name);
      UUID uuid = target.getUniqueId();
      boolean existed = RDBMSManager.getPassword(uuid) != null;
      if (existed)
        RDBMSManager.unregister(uuid);
      return new Result(uuid, existed);
    }, runnable -> scheduler.runTaskAsynchronously(plugin, runnable)).whenCompleteAsync(
      (result, error) -> {
        if (error != null) {
          BaseMessage.log(plugin, Level.SEVERE, "Failed to unregister: ", name, error);
          BaseMessage.send(plugin, sender, "sender.message.database_error");
          return;
        }
        if (!result.existed()) {
          BaseMessage.send(plugin, sender, "sender.message.unregister_not_registered", Placeholder.unparsed("target_name", name));
          return;
        }
        CacheManager.putPassword(result.uuid(), null);
        Player online = Bukkit.getPlayer(result.uuid());
        if (online != null) {
          BasePlayer lp = BaseCache.getPlayer(online);
          PaperPlayerData lpe = lp.extra(PaperPlayerData.class, PaperPlayerData::new);
          lpe.password = null;
          lpe.attempts.set(0);
          lpe.busy.set(false);
          UtilsManager.authChange(plugin, online, lp, lpe, false);
        }
        BaseMessage.send(plugin, sender, "sender.message.unregister_success", Placeholder.unparsed("target_name", name));
      }, runnable -> scheduler.runTask(plugin, runnable)
    );
  }
}
package me.ruasus.lrauth.paper.tasks;

import java.time.Duration;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;

import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.scheduler.BukkitScheduler;

import me.ruasus.lrauth.paper.classes.PaperPlayerData;
import me.ruasus.lrauth.paper.managers.CacheManager;
import me.ruasus.lrauth.paper.managers.UtilsManager;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.managers.BaseMessage;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer;

public class LoginTask {
  public static void run(BasePlugin plugin, Player player, BasePlayer lp, PaperPlayerData data, String password) {
    BukkitScheduler scheduler = Bukkit.getScheduler();
    CompletableFuture.supplyAsync(
      () -> UtilsManager.verify(plugin, password, data.password),
      runnable -> scheduler.runTaskAsynchronously(plugin, runnable)
    ).whenCompleteAsync(
      (verified, error) -> {
        data.busy.set(false);
        if (error != null) {
          BaseMessage.log(plugin, Level.SEVERE, "Failed to verify password: ", player.getName(), error);
          if (player.isOnline())
            BaseMessage.send(plugin, player, "sender.message.internal_error");
          return;
        }
        if (!player.isOnline() || lp.authed())
          return;
        if (!verified) {
          FileConfiguration config = plugin.configs.get("config");
          if (config.getBoolean("kick.enable") && data.attempts.incrementAndGet() >= config.getInt("kick.max_attempts")) {
            if (config.getBoolean("kick.tempban_instead")) {
              long minutes = (long) (config.getLong("kick.tempban_duration") * Math.pow(config.getDouble("kick.tempban_duration_multiplier"), CacheManager.nextBan(player.getUniqueId())));
              boolean permanent = minutes > TimeUnit.DAYS.toMinutes(36500);
              player.ban(
                PlainTextComponentSerializer.plainText().serialize(BaseMessage.parse(
                  plugin.configs.get("message"),
                  permanent ? "sender.message.permaban" : "sender.message.tempban",
                  player,
                  Placeholder.unparsed("duration", String.valueOf(minutes))
                ).orElse(Component.empty())),
                permanent ? null : Duration.ofMinutes(minutes),
                "LRAuth"
              );
            } else
              BaseMessage.kick(plugin, player, "sender.message.max_attempts");
            return;
          }
          BaseMessage.send(plugin, player, "sender.message.login_wrong_password");
          return;
        }
        UtilsManager.loggedIn(plugin, player, lp, "login_success");
      }, runnable -> scheduler.runTask(plugin, runnable)
    );
  }
}
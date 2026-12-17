package me.ruasus.lrauth.paper.tasks;

import java.util.concurrent.atomic.AtomicInteger;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.entity.Player;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.managers.BaseMessage;

public class RequestTask {
  public static ScheduledTask run(BasePlugin plugin, Player player, boolean registered) {
    AtomicInteger timeout = new AtomicInteger(plugin.configs.get("config").getInt("timeout"));
    String title = registered ? "sender.title.login" : "sender.title.register";
    return player.getScheduler().runAtFixedRate(plugin, task -> {
      int time = timeout.getAndDecrement();
      if (time <= 0)
        BaseMessage.kick(plugin, player, "sender.message.timeout_kick");
      else
        BaseMessage.sendTitle(plugin, player, title, Placeholder.unparsed("timeout", String.valueOf(time)));
    }, null, 1L, 20L);
  }

  public static void cancel(ScheduledTask pending) {
    if (pending != null)
      pending.cancel();
  }
}
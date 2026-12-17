package me.ruasus.lrvanish.velocity.tasks;

import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.slf4j.event.Level;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.managers.BaseMessage;
import me.ruasus.lrvanish.velocity.managers.ManagerRDBMS;

public class VanishTask {
  private static final ExecutorService executor = Executors.newSingleThreadExecutor();

  public static void close() {
    executor.shutdown();
    try {
      if (!executor.awaitTermination(10, TimeUnit.SECONDS))
        executor.shutdownNow();
    } catch (InterruptedException e) {
      executor.shutdownNow();
      Thread.currentThread().interrupt();
    }
  }

  public static void run(BasePlugin plugin, UUID uuid, boolean vanish) {
    executor.execute(() -> {
      try {
        ManagerRDBMS.vanish(uuid, vanish);
      } catch (Exception e) {
        BaseMessage.log(plugin, Level.ERROR, "Failed to save vanish:", uuid, e);
      }
    });
  }
}
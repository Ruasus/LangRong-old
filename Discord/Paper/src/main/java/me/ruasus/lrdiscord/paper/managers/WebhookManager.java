package me.ruasus.lrdiscord.paper.managers;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseJSON;
import me.ruasus.lrcore.paper.managers.BaseMessage;
import me.ruasus.lrdiscord.api.classes.DiscordServerData;
import me.ruasus.lrdiscord.common.utils.DiscordUtils;

import com.google.gson.JsonObject;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.logging.Level;

public class WebhookManager {
  private static final HttpClient client = HttpClient.newHttpClient();
  private static volatile JsonObject payloads = new JsonObject();

  private static HttpRequest request(String key, Duration timeout) {
    JsonObject payload = payloads.getAsJsonObject(key);
    DiscordServerData data = BaseCache.server.extra(DiscordServerData.class);
    if (payload == null || data == null || data.chatWebhook == null)
      return null;
    return HttpRequest.newBuilder(URI.create(DiscordUtils.WEBHOOK_PREFIX + data.chatWebhook)).timeout(timeout).header("Content-Type", "application/json").POST(HttpRequest.BodyPublishers.ofString(payload.toString())).build();
  }

  private static void handle(BasePlugin plugin, HttpResponse<Void> response, Throwable error) {
    if (error != null) {
      BaseMessage.log(plugin, Level.WARNING, "Failed to send webhook:", error);
      return;
    }
    if (response.statusCode() >= 300)
      BaseMessage.log(plugin, Level.WARNING, "Webhook returned HTTP", response.statusCode());
  }

  public static void open(BasePlugin plugin) {
    try {
      HttpRequest request = request("server_open", Duration.ofSeconds(5));
      if (request == null)
        return;
      client.sendAsync(request, HttpResponse.BodyHandlers.discarding()).whenComplete((response, error) -> handle(plugin, response, error));
    } catch (IllegalArgumentException e) {
      handle(plugin, null, e);
    }
  }

  public static void close(BasePlugin plugin) {
    try {
      HttpRequest request = request("server_close", Duration.ofSeconds(2));
      if (request == null)
        return;
      handle(plugin, client.send(request, HttpResponse.BodyHandlers.discarding()), null);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      handle(plugin, null, e);
    } catch (IOException | IllegalArgumentException e) {
      handle(plugin, null, e);
    }
  }

  public static void reload(BasePlugin plugin) {
    payloads = BaseJSON.load(plugin, "discord.json");
    ManagerRDBMS.loadServer();
  }
}
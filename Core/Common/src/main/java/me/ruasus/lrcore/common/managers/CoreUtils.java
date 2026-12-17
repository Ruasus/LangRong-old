package me.ruasus.lrcore.common.managers;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.Locale;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Supplier;

import com.google.gson.JsonParser;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.api.classes.LRServer;
import me.ruasus.lrcore.api.events.LREvent;
import me.ruasus.lrcore.api.placeholders.PlaceholderResolver;
import me.ruasus.lrcore.common.LRCoreProvider;
import me.ruasus.lrcore.common.apis.LRPlugin;
import me.ruasus.lrcore.common.placeholders.AbstractPlaceholderRegistry;

public class CoreUtils {
  private static final String AVATAR_URL = "https://mc-heads.net/avatar/";

  public static String lower(final String value) {
    return value.toLowerCase(Locale.ROOT);
  }

  public static String upper(final String value) {
    return value.toUpperCase(Locale.ROOT);
  }

  public static String avatar(final UUID uuid, final String textures) {
    if (textures != null) {
      try {
        String url = JsonParser.parseString(new String(Base64.getDecoder().decode(textures), StandardCharsets.UTF_8)).getAsJsonObject().getAsJsonObject("textures").getAsJsonObject("SKIN").get("url").getAsString();
        return AVATAR_URL + url.substring(url.lastIndexOf('/') + 1);
      } catch (RuntimeException e) {}
    }
    return AVATAR_URL + uuid;
  }

  public static void placeholder(final LRPlugin plugin, final String id, final PlaceholderResolver resolver) {
    core().getPlaceholders().register(plugin, id, resolver);
  }

  public static void registerPlaceholder(final AbstractPlaceholderRegistry<?> registry, final LRPlugin plugin) {
    player(registry, plugin, "player_name", LRPlayer::getName);
    player(registry, plugin, "player_ping", LRPlayer::getPing);
    player(registry, plugin, "player_prefix", LRPlayer::getPrefix);
    player(registry, plugin, "player_suffix", LRPlayer::getSuffix);
    player(registry, plugin, "player_world", LRPlayer::getWorld);
    server(registry, plugin, "server_display", LRServer::getDisplay);
    server(registry, plugin, "server_max_players", LRServer::getMaxPlayers);
    server(registry, plugin, "server_id", LRServer::getId);
    server(registry, plugin, "server_online", s -> s.getOnlinePlayers().size());
    server(registry, plugin, "server_unauth", s -> s.getUnauthPlayers().size());
    server(registry, plugin, "server_vanish", s -> s.getVanishedPlayers().size());
  }

  public static LRCoreProvider core() {
    return (LRCoreProvider) LRProvider.get();
  }

  public static <T extends LREvent> void post(final Class<T> type, final Supplier<? extends T> event) {
    core().getEventBus().post(type, event);
  }

  private static void player(final AbstractPlaceholderRegistry<?> registry, final LRPlugin plugin, final String id, final Function<LRPlayer, String> getter) {
    registry.register(plugin, id, (player, params) -> player != null ? getter.apply(player) : null);
  }

  private static void server(final AbstractPlaceholderRegistry<?> registry, final LRPlugin plugin, final String id, final Function<LRServer<?>, Object> getter) {
    registry.register(plugin, id, (player, params) -> {
      LRServer<?> server = player != null ? player.getNewServer() : null;
      return server != null ? String.valueOf(getter.apply(server)) : null;
    });
  }
}
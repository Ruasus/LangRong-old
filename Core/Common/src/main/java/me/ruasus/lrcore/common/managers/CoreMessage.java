package me.ruasus.lrcore.common.managers;

import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.StringJoiner;
import java.util.UUID;
import java.util.function.Function;

import net.kyori.adventure.identity.Identity;
import net.kyori.adventure.pointer.Pointered;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.Context;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.Tag;
import net.kyori.adventure.text.minimessage.tag.resolver.ArgumentQueue;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;

import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.api.classes.LRPlayer;
import me.ruasus.lrcore.api.classes.LRServer;

public class CoreMessage {
  private static final Map<String, Function<LRPlayer, String>> fields = Map.of(
    "lr_player_name", LRPlayer::getName,
    "lr_player_avatar", LRPlayer::getAvatar,
    "lr_player_ping", LRPlayer::getPing,
    "lr_player_prefix", LRPlayer::getPrefix,
    "lr_player_suffix", LRPlayer::getSuffix,
    "lr_player_world", LRPlayer::getWorld,
    "lr_player_old_server", player -> display(player.getOldServer()),
    "lr_player_new_server", player -> display(player.getNewServer())
  );
  private static final TagResolver senderTags = new TagResolver() {
    @Override
    public Tag resolve(final String name, final ArgumentQueue arguments, final Context context) {
      Function<LRPlayer, String> field = fields.get(name);
      Pointered target = context.target();
      if (field == null || target == null)
        return null;
      Optional<UUID> uuid = target.get(Identity.UUID);
      LRPlayer player = uuid.map(LRProvider.get()::getPlayer).orElse(null);
      if (player != null) {
        String value = field.apply(player);
        return value != null ? Tag.preProcessParsed(value) : null;
      }
      if (!name.equals("lr_player_name"))
        return null;
      return Tag.selfClosingInserting(Component.text(uuid.isPresent() ? target.getOrDefault(Identity.NAME, "") : "Console"));
    }

    @Override
    public boolean has(final String name) {
      return fields.containsKey(name);
    }
  };

  public static TagResolver audienceResolver(final LRPlayer player, final String type) {
    return TagResolver.resolver(
      Placeholder.unparsed(type + "_name", player.getName()),
      Placeholder.parsed(type + "_avatar", player.getAvatar()),
      Placeholder.parsed(type + "_ping", player.getPing()),
      Placeholder.parsed(type + "_prefix", player.getPrefix()),
      Placeholder.parsed(type + "_suffix", player.getSuffix()),
      Placeholder.parsed(type + "_world", player.getWorld()),
      Placeholder.parsed(type + "_old_server", display(player.getOldServer())),
      Placeholder.parsed(type + "_new_server", display(player.getNewServer()))
    );
  }

  public static TagResolver serverResolver(final LRServer<?> server) {
    return TagResolver.resolver(
      Placeholder.unparsed("lr_server_id", server.getId()),
      Placeholder.parsed("lr_server_display", server.getDisplay()),
      Placeholder.parsed("lr_server_max_players", String.valueOf(server.getMaxPlayers())),
      Placeholder.parsed("lr_server_online", String.valueOf(server.getOnlinePlayers().size())),
      Placeholder.parsed("lr_server_unauth", String.valueOf(server.getUnauthPlayers().size())),
      Placeholder.parsed("lr_server_vanish", String.valueOf(server.getVanishedPlayers().size()))
    );
  }

  public static Optional<Component> parse(final String message, final TagResolver... tags) {
    return parse(message, null, tags);
  }

  protected static Optional<Component> parse(final String message, final String prefix, final TagResolver... tags) {
    if (message == null || message.isEmpty())
      return Optional.empty();
    return Optional.of(deserialize(message, resolver(prefix, tags)));
  }

  protected static Optional<Component> parse(final String message, final String prefix, final Pointered target, final TagResolver... tags) {
    if (message == null || message.isEmpty())
      return Optional.empty();
    return Optional.of(deserialize(message, target, resolver(prefix, tags)));
  }

  protected static Component deserialize(final String input, final TagResolver... tagResolver) {
    return MiniMessage.miniMessage().deserialize(input, tagResolver);
  }

  protected static Component deserialize(final String input, final Pointered target, final TagResolver... tagResolver) {
    return MiniMessage.miniMessage().deserialize(input, target, tagResolver);
  }

  protected static Throwable logErr(final Object... args) {
    return args != null && args.length > 0 && args[args.length - 1] instanceof Throwable t ? t : null;
  }

  protected static String logOut(final Object... args) {
    if (args == null || args.length == 0)
      return "";
    Throwable cause = logErr(args);
    Instant now = Instant.now();
    StringJoiner sj = new StringJoiner(" ", "[" + (now.getEpochSecond() + now.getNano() / 1e9) + "] ", "");
    for (Object arg : args)
      if (cause == null || arg != cause)
        sj.add(String.valueOf(arg));
    return sj.toString();
  }

  private static String display(final LRServer<?> server) {
    return server != null ? server.getDisplay() : "";
  }

  private static TagResolver resolver(final String prefix, final TagResolver... tags) {
    return TagResolver.resolver(senderTags, TagResolver.resolver(tags), prefix != null ? Placeholder.parsed("prefix", prefix) : TagResolver.empty());
  }
}
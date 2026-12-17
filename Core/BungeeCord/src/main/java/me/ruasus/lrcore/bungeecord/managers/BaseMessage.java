package me.ruasus.lrcore.bungeecord.managers;

import java.util.Optional;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.tag.resolver.TagResolver;
import net.md_5.bungee.config.Configuration;

import me.ruasus.lrcore.common.managers.CoreMessage;

public class BaseMessage extends CoreMessage {
  public static Optional<Component> parse(Configuration yml, String path, TagResolver... tags) {
    return parse(yml.getString(path), yml.getString("prefix"), tags);
  }
}
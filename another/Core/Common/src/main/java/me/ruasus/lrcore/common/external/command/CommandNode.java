package me.ruasus.lrcore.common.external.command;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import me.ruasus.lrcore.common.external.model.AbsAudience;
import me.ruasus.lrcore.common.external.utils.Strings;

public final class CommandNode {
  private final String name;
  private final BiFunction<AbsAudience<?>, String, Collection<String>> suggestions;
  private final Map<String, CommandNode> children = new LinkedHashMap<>();
  private CommandNode argumentChild;
  private String permission;
  private Handler handler;

  public static CommandNode argument(BiFunction<AbsAudience<?>, String, Collection<String>> suggestions) {
    return new CommandNode("", suggestions);
  }

  public static CommandNode literal(String name) {
    return new CommandNode(Strings.lower(name), null);
  }

  private CommandNode(String name, BiFunction<AbsAudience<?>, String, Collection<String>> suggestions) {
    this.name = name;
    this.suggestions = suggestions;
  }

  public CommandNode executes(Handler handler) {
    this.handler = handler;
    return this;
  }

  public CommandNode permission(String permission) {
    this.permission = permission;
    return this;
  }

  public CommandNode then(CommandNode child) {
    if (child.suggestions != null)
      argumentChild = child;
    else
      children.put(child.name, child);
    return this;
  }

  public CommandNode argumentChild() {
    return argumentChild;
  }

  public Map<String, CommandNode> children() {
    return children;
  }

  public Handler handler() {
    return handler;
  }

  public String name() {
    return name;
  }

  public String permission() {
    return permission;
  }

  public BiFunction<AbsAudience<?>, String, Collection<String>> suggestions() {
    return suggestions;
  }

  @FunctionalInterface
  public interface Handler {
    void run(AbsAudience<?> sender, List<String> args);
  }
}
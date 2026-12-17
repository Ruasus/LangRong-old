package me.ruasus.lrcore.common.commands;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BiFunction;

import me.ruasus.lrcore.common.managers.CoreUtils;

public final class CommandNode<S> {
  @FunctionalInterface
  public interface Handler<S> {
    void run(S sender, List<String> args);
  }

  private final String name;
  private final BiFunction<S, String, Collection<String>> suggestions;
  private final Map<String, CommandNode<S>> children = new LinkedHashMap<>();
  private CommandNode<S> argumentChild;
  private String permission;
  private Handler<S> handler;

  private CommandNode(String name, BiFunction<S, String, Collection<String>> suggestions) {
    this.name = name;
    this.suggestions = suggestions;
  }

  public static <S> CommandNode<S> literal(String name) {
    return new CommandNode<>(CoreUtils.lower(name), null);
  }

  public static <S> CommandNode<S> argument(BiFunction<S, String, Collection<String>> suggestions) {
    return new CommandNode<>("", suggestions);
  }

  public CommandNode<S> permission(String permission) {
    this.permission = permission;
    return this;
  }

  public CommandNode<S> executes(Handler<S> handler) {
    this.handler = handler;
    return this;
  }

  public CommandNode<S> then(CommandNode<S> child) {
    if (child.suggestions != null)
      argumentChild = child;
    else
      children.put(child.name, child);
    return this;
  }

  public String name() {
    return name;
  }

  public String permission() {
    return permission;
  }

  public Handler<S> handler() {
    return handler;
  }

  public Map<String, CommandNode<S>> children() {
    return children;
  }

  public CommandNode<S> argumentChild() {
    return argumentChild;
  }

  public BiFunction<S, String, Collection<String>> suggestions() {
    return suggestions;
  }
}
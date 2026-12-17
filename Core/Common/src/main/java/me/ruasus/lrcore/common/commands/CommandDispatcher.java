package me.ruasus.lrcore.common.commands;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;

import me.ruasus.lrcore.common.managers.CoreUtils;

public final class CommandDispatcher<S> {
  private final CommandNode<S> root;
  private final BiPredicate<S, String> permissions;
  private final BiConsumer<S, String> messages;

  public CommandDispatcher(CommandNode<S> root, BiPredicate<S, String> permissions, BiConsumer<S, String> messages) {
    this.root = root;
    this.permissions = permissions;
    this.messages = messages;
  }

  private boolean allowed(S sender, CommandNode<S> node) {
    String permission = node.permission();
    return permission == null || permissions.test(sender, permission);
  }

  public void execute(S sender, List<String> args) {
    if (!allowed(sender, root)) {
      messages.accept(sender, "sender.message.no_permission");
      return;
    }
    CommandNode<S> node = root;
    CommandNode.Handler<S> handler = root.handler();
    List<String> consumed = new ArrayList<>();
    List<String> prefix = new ArrayList<>();
    int start = 0;
    int index = 0;
    while (index < args.size()) {
      String token = args.get(index);
      CommandNode<S> child = node.children().get(CoreUtils.lower(token));
      if (child == null) {
        child = node.argumentChild();
        if (child == null && node.suggestions() != null)
          child = node;
        if (child == null)
          break;
        consumed.add(token);
      }
      if (!allowed(sender, child)) {
        messages.accept(sender, "sender.message.no_permission");
        return;
      }
      node = child;
      index++;
      if (node.handler() != null) {
        handler = node.handler();
        prefix = new ArrayList<>(consumed);
        start = index;
      }
    }
    if (handler == null)
      return;
    prefix.addAll(args.subList(start, args.size()));
    handler.run(sender, prefix);
  }

  public List<String> complete(S sender, List<String> args) {
    if (!allowed(sender, root))
      return List.of();
    CommandNode<S> node = root;
    for (int index = 0; index < args.size() - 1; index++) {
      CommandNode<S> child = node.children().get(CoreUtils.lower(args.get(index)));
      if (child == null)
        child = node.argumentChild();
      if (child == null && node.suggestions() != null)
        child = node;
      if (child == null || !allowed(sender, child))
        return List.of();
      node = child;
    }
    String partial = args.isEmpty() ? "" : CoreUtils.lower(args.get(args.size() - 1));
    List<String> suggestions = new ArrayList<>();
    for (CommandNode<S> child : node.children().values()) {
      if (allowed(sender, child) && child.name().startsWith(partial))
        suggestions.add(child.name());
    }
    CommandNode<S> argument = node.argumentChild();
    if (argument == null && node.suggestions() != null && node.children().isEmpty())
      argument = node;
    if (argument == null || !allowed(sender, argument))
      return suggestions;
    for (String option : argument.suggestions().apply(sender, partial)) {
      if (CoreUtils.lower(option).startsWith(partial))
        suggestions.add(option);
    }
    return suggestions;
  }
}
package me.ruasus.lrcore.common.external.command;

import java.util.ArrayList;
import java.util.List;

import me.ruasus.lrcore.common.external.model.AbsAudience;
import me.ruasus.lrcore.common.external.utils.Perms;
import me.ruasus.lrcore.common.external.utils.Strings;

public final class CommandDispatcher {
  private final CommandNode root;

  public CommandDispatcher(CommandNode root) {
    this.root = root;
  }

  public List<String> complete(AbsAudience<?> sender, List<String> args) {
    if (!allowed(sender, root))
      return List.of();
    CommandNode node = root;
    for (int index = 0; index < args.size() - 1; index++) {
      CommandNode child = node.children().get(Strings.lower(args.get(index)));
      if (child == null)
        child = node.argumentChild();
      if (child == null || !allowed(sender, child))
        return List.of();
      node = child;
    }
    String partial = args.isEmpty() ? "" : Strings.lower(args.get(args.size() - 1));
    List<String> suggestions = new ArrayList<>();
    for (CommandNode child : node.children().values())
      if (allowed(sender, child) && child.name().startsWith(partial))
        suggestions.add(child.name());
    CommandNode argument = node.argumentChild();
    if (argument == null || !allowed(sender, argument))
      return suggestions;
    for (String option : argument.suggestions().apply(sender, partial))
      if (Strings.lower(option).startsWith(partial))
        suggestions.add(option);
    return suggestions;
  }

  public void execute(AbsAudience<?> sender, List<String> args) {
    if (!allowed(sender, root))
      return; // TODO Later
    CommandNode node = root;
    CommandNode.Handler handler = root.handler();
    List<String> consumed = new ArrayList<>();
    List<String> prefix = new ArrayList<>();
    int start = 0;
    int index = 0;
    while (index < args.size()) {
      String token = args.get(index);
      CommandNode child = node.children().get(Strings.lower(token));
      if (child == null) {
        child = node.argumentChild();
        if (child == null)
          break;
        consumed.add(token);
      }
      if (!allowed(sender, child))
        return; // TODO Later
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

  private boolean allowed(AbsAudience<?> sender, CommandNode node) {
    String permission = node.permission();
    return permission == null || Perms.has(sender::hasPermission, permission);
  }
}
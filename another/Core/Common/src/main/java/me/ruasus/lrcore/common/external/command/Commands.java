package me.ruasus.lrcore.common.external.command;

import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;

public final class Commands {
  private Commands() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static CommandNode reload(PureLRPlugin<?> plugin, String name) {
    return CommandNode.literal("reload").permission("langrong." + name + ".reload").executes((sender, args) -> {
      if (!args.isEmpty())
        return;
      plugin.reload();
      // TODO Later
    });
  }
}
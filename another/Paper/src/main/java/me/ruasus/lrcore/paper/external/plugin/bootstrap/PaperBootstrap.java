package me.ruasus.lrcore.paper.external.plugin.bootstrap;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.BukkitBootstrap;
import me.ruasus.lrcore.bukkit.internal.plugin.CoreBukkit;
import me.ruasus.lrcore.paper.external.model.PaperConsole;
import me.ruasus.lrcore.paper.internal.plugin.CorePaper;

public class PaperBootstrap extends BukkitBootstrap {
  /**
   * {@inheritDoc}
   */
  @Override
  public Platform.Type getType() {
    return Platform.Type.PAPER;
  }

  @Override
  protected CorePaper createPlugin() {
    return new CorePaper(this);
  }

  @Override
  protected PaperConsole createConsole(CorePaper plugin) {
    return new PaperConsole(plugin);
  }
}

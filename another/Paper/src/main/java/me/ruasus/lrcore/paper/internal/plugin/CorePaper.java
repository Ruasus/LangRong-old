package me.ruasus.lrcore.paper.internal.plugin;

import me.ruasus.lrcore.bukkit.internal.plugin.CoreBukkit;
import me.ruasus.lrcore.paper.external.plugin.bootstrap.PaperBootstrap;

public class CorePaper extends CoreBukkit<PaperBootstrap> {
  public CorePaper(PaperBootstrap bootstrap) {
    super(bootstrap);
  }
}
package me.ruasus.lrcore.purpur.external.plugin.bootstrap;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.paper.external.plugin.bootstrap.PaperBootstrap;

public class PurpurBootstrap extends PaperBootstrap {
  /**
   * {@inheritDoc}
   */
  @Override
  public Platform.Type getType() {
    return Platform.Type.PURPUR;
  }
}

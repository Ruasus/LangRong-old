package me.ruasus.lrauth.common.self.all.plugin;

import me.ruasus.lrauth.common.model.manager.player.ImplLRPlayerDataManager;
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public abstract class PureAuth<B extends LRPluginBootstrap> extends PureLRPlugin<B> {
  private ImplLRPlayerDataManager playerDataManager;

  protected PureAuth(B bootstrap) {
    super(bootstrap);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getPluginName() {
    return "LRAuth";
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String[] provideResources() {
    return new String[]{"config.yml"};
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPostEnable() {
    this.playerDataManager = new ImplLRPlayerDataManager();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onPostDisable() {
    this.playerDataManager = null;
  }

  public final ImplLRPlayerDataManager getPlayerDataManager() {
    return playerDataManager;
  }
}
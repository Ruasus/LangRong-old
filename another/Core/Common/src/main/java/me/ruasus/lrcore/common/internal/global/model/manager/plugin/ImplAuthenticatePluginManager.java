package me.ruasus.lrcore.common.internal.global.model.manager.plugin;

import me.ruasus.lrcore.api.model.manager.plugin.AuthenticatePluginManager;
import me.ruasus.lrcore.common.external.model.manager.SetManager;
import me.ruasus.lrcore.common.external.utils.Strings;

public class ImplAuthenticatePluginManager extends SetManager<String> implements AuthenticatePluginManager {
  /**
   * {@inheritDoc}
   */
  @Override
  public void addPlugin(String name) {
    add(Strings.lower(name));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void removePlugin(String name) {
    remove(Strings.lower(name));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean empty() {
    return isEmpty();
  }
}
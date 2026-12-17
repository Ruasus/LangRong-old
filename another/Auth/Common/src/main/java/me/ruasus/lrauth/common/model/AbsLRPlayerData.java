package me.ruasus.lrauth.common.model;

import me.ruasus.lrauth.api.model.AuthPlayerData;

public abstract class AbsLRPlayerData implements AuthPlayerData {
  private volatile boolean authenticated;

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean isAuthenticated() {
    return authenticated;
  }

  public void setAuthenticated(boolean authenticated) {
    this.authenticated = authenticated;
  }
}
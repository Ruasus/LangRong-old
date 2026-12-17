package me.ruasus.lrcore.common.internal.global.model;

import me.ruasus.lrcore.api.model.LRServer;
import me.ruasus.lrcore.common.external.utils.Strings;

public abstract class PureServer<S> implements LRServer {
  private final S session;
  private String id;
  private String display;

  public PureServer(S session, String id) {
    this.session = session;
    setId(id);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getId() {
    return id;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public final String getDisplay() {
    return display != null ? display : id;
  }

  public final S getSession() {
    return session;
  }

  public final void setId(String id) {
    this.id = Strings.lower(id);
  }

  public final void setDisplay(String display) {
    this.display = display != null ? display + "<reset>" : null;
  }
}
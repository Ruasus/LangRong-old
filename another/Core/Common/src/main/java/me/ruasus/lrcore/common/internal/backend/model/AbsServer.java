package me.ruasus.lrcore.common.internal.backend.model;

import me.ruasus.lrcore.common.internal.global.model.PureServer;

public abstract class AbsServer<S> extends PureServer<S> {
  public AbsServer(S session, String id) {
    super(session, id);
  }
}
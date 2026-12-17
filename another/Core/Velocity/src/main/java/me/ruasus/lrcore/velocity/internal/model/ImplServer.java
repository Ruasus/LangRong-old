package me.ruasus.lrcore.velocity.internal.model;

import com.velocitypowered.api.proxy.server.RegisteredServer;

import me.ruasus.lrcore.common.internal.proxy.model.AbsServer;


public final class ImplServer extends AbsServer<RegisteredServer> {
  public ImplServer(RegisteredServer session) {
    super(session, session.getServerInfo().getName());
  }
}
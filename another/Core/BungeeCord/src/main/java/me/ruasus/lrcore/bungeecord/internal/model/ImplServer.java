package me.ruasus.lrcore.bungeecord.internal.model;

import me.ruasus.lrcore.common.internal.proxy.model.AbsServer;
import net.md_5.bungee.api.config.ServerInfo;

public class ImplServer extends AbsServer<ServerInfo> {
  public ImplServer(ServerInfo session) {
    super(session, session.getName());
  }
}
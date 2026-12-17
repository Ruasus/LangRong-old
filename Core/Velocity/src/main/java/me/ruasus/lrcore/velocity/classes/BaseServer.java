package me.ruasus.lrcore.velocity.classes;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.proxy.server.RegisteredServer;

import me.ruasus.lrcore.common.classes.CoreServer;

public class BaseServer extends CoreServer<RegisteredServer, Player> {
  public BaseServer(RegisteredServer session) {
    super(session, session.getServerInfo().getName());
  }
}
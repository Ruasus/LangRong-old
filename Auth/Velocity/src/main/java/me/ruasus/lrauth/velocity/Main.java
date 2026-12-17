package me.ruasus.lrauth.velocity;

import java.nio.file.Path;

import com.google.inject.Inject;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import me.ruasus.lrauth.common.managers.AuthUtils;
import me.ruasus.lrauth.velocity.commands.lrauthvelocity.LRAuthVelocity;
import me.ruasus.lrauth.velocity.listeners.MainListener;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.listeners.BaseListener;

public class Main extends BasePlugin {
  @Inject
  public Main(ProxyServer proxy, Logger logger, @DataDirectory Path dataDir, PluginContainer container) {
    super(proxy, logger, dataDir, container);
  }

  @Override
  public void onBat() {
    AuthUtils.registerPlaceholder(this);
    // Commands
    new LRAuthVelocity(this);
  }

  @Override
  public BaseListener getListener() {
    return new MainListener(this);
  }
}
package me.ruasus.lrdiscord.velocity;

import java.nio.file.Path;

import com.google.inject.Inject;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrdiscord.common.utils.DiscordUtils;
import me.ruasus.lrdiscord.velocity.commands.lrdiscordvelocity.LRDiscordVelocity;
import me.ruasus.lrdiscord.velocity.hooks.lrcore._LRCore;
import me.ruasus.lrdiscord.velocity.managers.ManagerRDBMS;

public class Main extends BasePlugin {
  @Inject
  public Main(ProxyServer proxy, Logger logger, @DataDirectory Path dataDir, PluginContainer container) {
    super(proxy, logger, dataDir, container);
  }

  @Override
  public void onBat() {
    DiscordUtils.register(this);
    // Hooks
    enableIfPresent(new _LRCore(this));
    // Commands
    new LRDiscordVelocity(this);
  }

  // @Override
  // public BaseListener getListener() {
  //   return new MainListener(this);
  // }

  @Override
  public void onReload() {
    ManagerRDBMS.reload();
  }
}
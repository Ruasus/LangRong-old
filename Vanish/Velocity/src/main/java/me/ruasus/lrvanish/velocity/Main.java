package me.ruasus.lrvanish.velocity;

import java.nio.file.Path;

import com.google.inject.Inject;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.listeners.BaseListener;
import me.ruasus.lrvanish.common.managers.VanishUtils;
import me.ruasus.lrvanish.velocity.commands.lrvanishvelocity.LRVanishVelocity;
import me.ruasus.lrvanish.velocity.commands.vanish.Vanish;
import me.ruasus.lrvanish.velocity.listeners.MainListener;
import me.ruasus.lrvanish.velocity.managers.CacheManager;
import me.ruasus.lrvanish.velocity.managers.ManagerRDBMS;
import me.ruasus.lrvanish.velocity.tasks.VanishTask;

public class Main extends BasePlugin {
  @Inject
  public Main(ProxyServer proxy, Logger logger, @DataDirectory Path dataDir, PluginContainer container) {
    super(proxy, logger, dataDir, container);
  }

  @Override
  public void onBat() {
    VanishUtils.registerPlaceholder(this);
    // Commands
    new LRVanishVelocity(this);
    new Vanish(this);
  }

  @Override
  public void onTat() {
    VanishTask.close();
  }

  @Override
  public void onReload() {
    ManagerRDBMS.reload();
    CacheManager.reload(this, false);
  }

  @Override
  public BaseListener getListener() {
    return new MainListener(this);
  }

  @Override
  public String[] extraYML() {
    return new String[]{"config.yml"};
  }
}
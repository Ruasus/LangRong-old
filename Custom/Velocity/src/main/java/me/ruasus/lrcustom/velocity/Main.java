package me.ruasus.lrcustom.velocity;

import java.nio.file.Path;
import java.util.Set;

import com.google.inject.Inject;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.listeners.BaseListener;
import me.ruasus.lrcustom.velocity.listeners.MainListener;
import me.ruasus.lrcustom.velocity.managers.CacheManager;
import me.ruasus.lrcustom.velocity.tasks.TablistTask;
import me.ruasus.lrcustom.velocity.commands.lrcustomvelocity.LRCustomVelocity;
import me.ruasus.lrcustom.velocity.hooks.lrauth._LRAuth;
import me.ruasus.lrcustom.velocity.hooks.lrvanish._LRVanish;

public class Main extends BasePlugin {
  @Inject
  public Main(ProxyServer proxy, Logger logger, @DataDirectory Path dataDir, PluginContainer container) {
    super(proxy, logger, dataDir, container);
  }

  @Override
  public void onBat() {
    // Hooks
    enableIfPresent(new _LRAuth(this));
    enableIfPresent(new _LRVanish(this));
    // Commands
    new LRCustomVelocity(this);
  }

  @Override
  public void onReloaded() {
    CacheManager.reload(this);
    TablistTask.reload(this);
  }

  @Override
  public void onTat() {
    TablistTask.cancel();
  }

  @Override
  public BaseListener getListener() {
    return new MainListener(this);
  }

  @Override
  public String[] extraYML() {
    return new String[]{"config.yml"};
  }

  @Override
  public Set<String> dynamic(String file) {
    return file.equals("config.yml") ? Set.of("tablist.contents", "tablist.headers", "tablist.footers") : Set.of();
  }
}
package me.ruasus.lrshield.velocity;

import java.nio.file.Path;
import java.util.Set;

import com.google.inject.Inject;
import com.velocitypowered.api.plugin.PluginContainer;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.listeners.BaseListener;
import me.ruasus.lrshield.velocity.commands.lrshieldvelocity.LRShieldVelocity;
import me.ruasus.lrshield.velocity.hooks.lrauth._LRAuth;
import me.ruasus.lrshield.velocity.listeners.MainListener;
import me.ruasus.lrshield.velocity.managers.CacheManager;

public class Main extends BasePlugin {
  @Inject
  public Main(ProxyServer proxy, Logger logger, @DataDirectory Path dataDir, PluginContainer container) {
    super(proxy, logger, dataDir, container);
  }

  @Override
  public void onBat() {
    // Hooks
    enableIfPresent(new _LRAuth(this));
    // Commands
    new LRShieldVelocity(this);
  }

  @Override
  public void onReload() {
    CacheManager.reload(this);
  }

  @Override
  public BaseListener getListener() {
    return new MainListener(this);
  }

  @Override
  public String[] extraYML() {
    return new String[]{"groups.yml"};
  }

  @Override
  public Set<String> dynamic(String file) {
    return file.equals("groups.yml") ? Set.of("") : Set.of();
  }
}
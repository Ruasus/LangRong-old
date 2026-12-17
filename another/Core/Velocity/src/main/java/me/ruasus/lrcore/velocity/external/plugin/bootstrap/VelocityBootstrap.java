package me.ruasus.lrcore.velocity.external.plugin.bootstrap;

import java.io.InputStream;
import java.nio.file.Path;

import com.google.inject.Inject;
import com.velocitypowered.api.event.Subscribe;
import com.velocitypowered.api.event.proxy.ProxyInitializeEvent;
import com.velocitypowered.api.event.proxy.ProxyShutdownEvent;
import com.velocitypowered.api.plugin.annotation.DataDirectory;
import com.velocitypowered.api.proxy.ProxyServer;
import org.slf4j.Logger;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;
import me.ruasus.lrcore.common.external.plugin.logging.Slf4jLogger;
import me.ruasus.lrcore.common.external.utils.BuildInfo;
import me.ruasus.lrcore.velocity.external.model.VelocityConsole;
import me.ruasus.lrcore.velocity.internal.plugin.CoreVelocity;

public class VelocityBootstrap implements LRPluginBootstrap {
  private final CoreVelocity plugin;
  private final PluginLogger logger;
  private final VelocityConsole console;

  @Inject
  @DataDirectory
  private Path dataDirectory;

  @Inject
  private ProxyServer proxy;

  @Inject
  public VelocityBootstrap(Logger logger) {
    this.logger = new Slf4jLogger(logger);
    this.plugin = new CoreVelocity(this);
    this.console = new VelocityConsole(plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Platform.Type getType() {
    return Platform.Type.VELOCITY;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getVersion() {
    return BuildInfo.VERSION;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Path getDataDirectory() {
    return dataDirectory.toAbsolutePath();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public PluginLogger getPluginLogger() {
    return logger;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public VelocityConsole getConsole() {
    return console;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public InputStream getResourceStream(String name) {
    return plugin.getClass().getClassLoader().getResourceAsStream(name);
  }

  public ProxyServer getProxy() {
    return proxy;
  }

  @Subscribe(priority = Short.MAX_VALUE)
  public void onEnable(ProxyInitializeEvent event) {
    try {
      plugin.load();
    } finally {}
    try {
      plugin.enable();
    } finally {}
  }

  @Subscribe(priority = Short.MIN_VALUE)
  public void onDisable(ProxyShutdownEvent event) {
    try {
      plugin.disable();
    } finally {}
  }
}
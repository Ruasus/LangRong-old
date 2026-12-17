package me.ruasus.lrcore.bungeecord.external.plugin.bootstrap;

import java.io.InputStream;
import java.nio.file.Path;

import net.md_5.bungee.api.plugin.Plugin;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.bungeecord.external.model.BungeeCordConsole;
import me.ruasus.lrcore.bungeecord.internal.plugin.CoreBungeeCord;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.logging.JavaLogger;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;

public class BungeeCordBootstrap extends Plugin implements LRPluginBootstrap {
  private final CoreBungeeCord plugin;
  private PluginLogger logger;
  private final BungeeCordConsole console;

  public BungeeCordBootstrap() {
    this.plugin = new CoreBungeeCord(this);
    this.console = new BungeeCordConsole(plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Platform.Type getType() {
    return Platform.Type.BUNGEECORD;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public String getVersion() {
    return getDescription().getVersion();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Path getDataDirectory() {
    return getDataFolder().toPath().toAbsolutePath();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public PluginLogger getPluginLogger() {
    if (logger != null)
      return logger;
    throw new IllegalStateException("Logger has not been initialised yet");
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public BungeeCordConsole getConsole() {
    return console;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public InputStream getResourceStream(String name) {
    return getResourceAsStream(name);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onLoad() {
    logger = new JavaLogger(getLogger());
    try {
      plugin.load();
    } finally {}
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onEnable() {
    try {
      plugin.enable();
    } finally {}
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onDisable() {
    try {
      plugin.disable();
    } finally {}
  }
}
package me.ruasus.lrcore.bukkit.external.plugin.bootstrap;

import java.io.InputStream;
import java.nio.file.Path;

import org.bukkit.plugin.java.JavaPlugin;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.bukkit.external.plugin.bootstrap.model.BukkitConsole;
import me.ruasus.lrcore.bukkit.internal.plugin.CoreBukkit;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.plugin.logging.JavaLogger;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;

public class BukkitBootstrap extends JavaPlugin implements LRPluginBootstrap {
  private CoreBukkit<BukkitBootstrap> plugin;
  private BukkitConsole console;
  private final PluginLogger logger;

  public BukkitBootstrap() {
    this.logger = new JavaLogger(getLogger());
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public Platform.Type getType() {
    return Platform.Type.BUKKIT;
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
    return logger;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public BukkitConsole getConsole() {
    return console;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public InputStream getResourceStream(String name) {
    return getResource(name);
  }

  protected CoreBukkit<BukkitBootstrap> createPlugin() {
    return new CoreBukkit<BukkitBootstrap>(this);
  }

  protected BukkitConsole createConsole(CoreBukkit<BukkitBootstrap> plugin) {
    return new BukkitConsole(plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void onLoad() {
    try {
      plugin = createPlugin();
      console = createConsole(plugin);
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
      console = null;
      plugin = null;
    } finally {}
  }
}
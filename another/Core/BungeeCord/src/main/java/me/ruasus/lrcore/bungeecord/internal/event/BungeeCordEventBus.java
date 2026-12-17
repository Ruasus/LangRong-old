package me.ruasus.lrcore.bungeecord.internal.event;

import java.util.logging.Handler;
import java.util.logging.LogRecord;

import net.md_5.bungee.api.plugin.Listener;
import net.md_5.bungee.api.plugin.Plugin;
import me.ruasus.lrcore.bungeecord.external.plugin.bootstrap.BungeeCordBootstrap;
import me.ruasus.lrcore.bungeecord.internal.plugin.CoreBungeeCord;
import me.ruasus.lrcore.common.external.event.AbsEventBus;

public class BungeeCordEventBus extends AbsEventBus<Plugin, BungeeCordBootstrap> implements Listener {
  public BungeeCordEventBus(CoreBungeeCord plugin) {
    super(plugin);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void close() {
    for (Plugin plugin : getPlugin().getBootstrap().getProxy().getPluginManager().getPlugins())
      for (Handler handler : plugin.getLogger().getHandlers())
        if (handler instanceof UnloadHookLoggerHandler)
          plugin.getLogger().removeHandler(handler);
    super.close();
  }

  /**
   * {@inheritDoc}
   */
  @Override
  protected Plugin checkPlugin(Object plugin) throws IllegalArgumentException {
    if (plugin instanceof Plugin p) {
      Handler[] handlers = p.getLogger().getHandlers();
      for (Handler handler : handlers)
        if (handler instanceof UnloadHookLoggerHandler)
          return p;
      p.getLogger().addHandler(new UnloadHookLoggerHandler(p));
      return p;
    }
    throw new IllegalArgumentException("Object " + plugin + " (" + plugin.getClass().getName() + ") is not a plugin.");
  }

  private final class UnloadHookLoggerHandler extends Handler {
    private final Plugin plugin;

    private UnloadHookLoggerHandler(Plugin plugin) {
      this.plugin = plugin;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void publish(LogRecord record) {}

    /**
     * {@inheritDoc}
     */
    @Override
    public void flush() {}

    /**
     * {@inheritDoc}
     */
    @Override
    public void close() {
      unregisterHandlers(this.plugin);
    }
  }
}
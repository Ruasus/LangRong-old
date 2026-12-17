package me.ruasus.lrcore.common.external.plugin.bootstrap;

import java.io.InputStream;
import java.nio.file.Path;

import me.ruasus.lrcore.api.platform.Platform;
import me.ruasus.lrcore.common.external.model.AbsConsole;
import me.ruasus.lrcore.common.external.plugin.logging.PluginLogger;

public interface LRPluginBootstrap {
  Platform.Type getType();
  
  String getVersion();

  Path getDataDirectory();

  PluginLogger getPluginLogger();

  AbsConsole<?> getConsole();

  InputStream getResourceStream(String name);
}
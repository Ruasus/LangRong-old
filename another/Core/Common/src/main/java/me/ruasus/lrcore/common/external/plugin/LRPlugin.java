package me.ruasus.lrcore.common.external.plugin;

import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;

public interface LRPlugin {
  String getPluginName();

  String getAuthor();

  LRPluginBootstrap getBootstrap();
}
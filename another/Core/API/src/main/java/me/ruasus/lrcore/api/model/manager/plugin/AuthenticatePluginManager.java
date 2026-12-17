package me.ruasus.lrcore.api.model.manager.plugin;

public interface AuthenticatePluginManager {
  void addPlugin(String name);

  void removePlugin(String name);

  boolean empty();
}
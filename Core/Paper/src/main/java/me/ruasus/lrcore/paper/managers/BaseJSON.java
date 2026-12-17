package me.ruasus.lrcore.paper.managers;

import com.google.gson.JsonObject;

import me.ruasus.lrcore.common.managers.CoreJSON;
import me.ruasus.lrcore.paper.BasePlugin;

public class BaseJSON {
  public static JsonObject load(BasePlugin plugin, String name) {
    return CoreJSON.load(plugin.getDataFolder().toPath().resolve(name), plugin.getClass().getClassLoader().getResource(name));
  }
}
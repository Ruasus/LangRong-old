package me.ruasus.lrcore.velocity.managers;

import com.google.gson.JsonObject;

import me.ruasus.lrcore.common.managers.CoreJSON;
import me.ruasus.lrcore.velocity.BasePlugin;

public class BaseJSON {
  public static JsonObject load(BasePlugin plugin, String name) {
    return CoreJSON.load(plugin.dataDir.resolve(name), plugin.getClass().getClassLoader().getResource(name));
  }
}
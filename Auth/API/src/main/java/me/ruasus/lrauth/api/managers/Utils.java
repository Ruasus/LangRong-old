package me.ruasus.lrauth.api.managers;

import java.util.Set;

public class Utils {
  private static final Set<String> cmds = Set.of("l", "login", "reg", "register");

  public static Set<String> getCommands() {
    return cmds;
  }
}
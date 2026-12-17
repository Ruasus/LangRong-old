package me.ruasus.lrcore.common.managers;

import java.util.function.Predicate;

public class CorePerms {
  public static boolean has(final Predicate<String> check, final String permission) {
    if (check.test(permission))
      return true;
    int index = permission.lastIndexOf('.');
    while (index > 0) {
      if (check.test(permission.substring(0, index) + ".*"))
        return true;
      index = permission.lastIndexOf('.', index - 1);
    }
    return false;
  }
}
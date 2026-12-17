package me.ruasus.lrcore.common.external.utils;

import java.util.Locale;

public final class Strings {
  private Strings() {
    throw new UnsupportedOperationException("This class cannot be instantiated.");
  }

  public static String formatPing(final long ping) {
    return "<" + (ping < 100 ? "green" : ping < 200 ? "yellow" : "red") + ">" + ping + "ms";
  }

  public static String lower(final String value) {
    return value.toLowerCase(Locale.ROOT);
  }

  public static String upper(final String value) {
    return value.toUpperCase(Locale.ROOT);
  }
}
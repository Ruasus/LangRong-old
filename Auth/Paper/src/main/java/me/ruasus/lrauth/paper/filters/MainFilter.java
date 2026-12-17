package me.ruasus.lrauth.paper.filters;

import org.apache.logging.log4j.core.filter.AbstractFilter;
import org.apache.logging.log4j.core.LogEvent;
import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.Level;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.message.Message;

import me.ruasus.lrcore.common.managers.CoreUtils;

public class MainFilter extends AbstractFilter {
  private static final String[] cmds = {
    "issued server command: /lrauth:login ",
    "issued server command: /lrauth:l ",
    "issued server command: /lrauth:register ",
    "issued server command: /lrauth:reg ",
    "issued server command: /lrauth:changepassword ",
    "issued server command: /lrauth:changepass ",
    "issued server command: /lrauth:cp ",
    "issued server command: /login ",
    "issued server command: /l ",
    "issued server command: /register ",
    "issued server command: /reg ",
    "issued server command: /changepassword ",
    "issued server command: /changepass ",
    "issued server command: /cp "
  };

  private static boolean isSensitive(Message msg) {
    return msg != null && isSensitive(msg.getFormattedMessage());
  }

  private static boolean isSensitive(String msg) {
    if (msg == null)
      return false;
    msg = CoreUtils.lower(msg);
    for (String cmd : cmds)
      if (msg.contains(cmd))
        return true;
    return false;
  }

  @Override
  public Result filter(LogEvent event) {
    return isSensitive(event.getMessage()) ? Result.DENY : Result.NEUTRAL;
  }

  @Override
  public Result filter(Logger logger, Level level, Marker marker, Message msg, Throwable t) {
    return isSensitive(msg) ? Result.DENY : Result.NEUTRAL;
  }

  @Override
  public Result filter(Logger logger, Level level, Marker marker, String msg, Object... params) {
    return isSensitive(msg) ? Result.DENY : Result.NEUTRAL;
  }

  @Override
  public Result filter(Logger logger, Level level, Marker marker, Object msg, Throwable t) {
    return isSensitive(String.valueOf(msg)) ? Result.DENY : Result.NEUTRAL;
  }
}
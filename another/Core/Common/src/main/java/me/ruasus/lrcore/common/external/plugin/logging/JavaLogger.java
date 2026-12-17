package me.ruasus.lrcore.common.external.plugin.logging;

import java.util.logging.Level;
import java.util.logging.Logger;

public class JavaLogger implements PluginLogger {
  private final Logger logger;

  public JavaLogger(Logger logger) {
    this.logger = logger;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void info(String s) {
    this.logger.info(s);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void warn(String s) {
    this.logger.warning(s);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void warn(String s, Throwable t) {
    this.logger.log(Level.WARNING, s, t);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void severe(String s) {
    this.logger.severe(s);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void severe(String s, Throwable t) {
    this.logger.log(Level.SEVERE, s, t);
  }
}
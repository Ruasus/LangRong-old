package me.ruasus.lrcore.common.external.plugin.logging;

import org.slf4j.Logger;

public class Slf4jLogger implements PluginLogger {
  private final Logger logger;

  public Slf4jLogger(Logger logger) {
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
    this.logger.warn(s);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void warn(String s, Throwable t) {
    this.logger.warn(s, t);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void severe(String s) {
    this.logger.error(s);
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public void severe(String s, Throwable t) {
    this.logger.error(s, t);
  }
}
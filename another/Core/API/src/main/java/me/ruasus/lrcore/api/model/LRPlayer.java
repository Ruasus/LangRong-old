package me.ruasus.lrcore.api.model;

import java.util.UUID;

public interface LRPlayer {
  /**
   * Checks whether this player has the specified permission.
   *
   * @param permission the permission to check
   * @return {@code true} if this player has the permission, otherwise {@code false}
   */
  boolean hasPermission(String permission);

  /**
   * Gets the unique identifier of this player.
   *
   * @return the player UUID
   */
  UUID getUUID();

  /**
   * Gets the name of this player.
   *
   * @return the player name
   * @throws UnsupportedOperationException if this method is not supported
   */
  String getName();

  /**
   * Gets the avatar URL of this player.
   *
   * @return the avatar URL
   */
  String getAvatar();

  /**
   * Gets the prefix of this player.
   *
   * @return the player prefix
   */
  String getPrefix();

  /**
   * Gets the suffix of this player.
   *
   * @return the player suffix
   */
  String getSuffix();

  /**
   * Gets the server this player is currently connected to.
   *
   * @return the current server
   */
  LRServer getCurrentServer();

  /**
   * Gets the server this player was previously connected to.
   * 
   * @throws UnsupportedOperationException if this method is not supported on the current platform
   */
  default LRServer getPreviousServer() {
    throw new UnsupportedOperationException("This method is only supported on proxy platforms.");
  }

  /**
   * Gets the name of the world this player is currently in.
   *
   * @return the world name
   */
  String getWorld();

  /**
   * Gets the latency of this player in milliseconds.
   *
   * @return the ping in milliseconds
   */
  long getPing();
}
package me.ruasus.lrdiscord.api.classes;

public class DiscordPlayerData {
  private volatile Long discordId;

  public Long getDiscordId() {
    return discordId;
  }

  public void setDiscordId(Long discordId) {
    this.discordId = discordId;
  }
}
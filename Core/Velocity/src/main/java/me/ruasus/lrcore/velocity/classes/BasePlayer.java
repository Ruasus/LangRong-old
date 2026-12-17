package me.ruasus.lrcore.velocity.classes;

import java.util.UUID;

import com.velocitypowered.api.proxy.Player;
import com.velocitypowered.api.util.GameProfile;

import me.ruasus.lrcore.common.classes.CorePlayer;
import me.ruasus.lrcore.common.managers.CoreUtils;

public class BasePlayer extends CorePlayer<Player> {
  private volatile BaseServer newServer;
  private volatile BaseServer oldServer;
  private volatile String world = "";

  public BasePlayer(Player player) {
    super(player);
      setAvatar(CoreUtils.avatar(player.getUniqueId(), player.getGameProfile().getProperties().stream().filter(property -> property.getName().equals("textures")).map(GameProfile.Property::getValue).findFirst().orElse(null)));
  }

  private void sync() {
    BaseServer server = newServer;
    if (server != null)
      server.update(this);
  }

  @Override
  public BaseServer getNewServer() {
    return newServer;
  }

  @Override
  public BaseServer getOldServer() {
    return oldServer;
  }

  @Override
  public String getPing() {
    return formatPing(getSession().getPing());
  }

  @Override
  public String getName() {
    return getSession().getUsername();
  }

  @Override
  public String getWorld() {
    return world;
  }

  @Override
  public UUID getUUID() {
    return getSession().getUniqueId();
  }

  @Override
  public void setAuth(boolean auth) {
    super.setAuth(auth);
    sync();
  }

  @Override
  public void setVanish(boolean vanish) {
    super.setVanish(vanish);
    sync();
  }

  public void setNewServer(BaseServer server) {
    BaseServer prev = newServer;
    this.newServer = server;
    if (prev != null && prev != server)
      prev.remove(this);
    if (server != null)
      server.update(this);
  }

  public void setOldServer(BaseServer server) {
    this.oldServer = server;
  }

  public void setWorld(String name) {
    this.world = name != null ? name : "";
  }
}
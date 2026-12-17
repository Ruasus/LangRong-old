package me.ruasus.lrcore.paper.classes;

import java.util.UUID;

import org.bukkit.entity.Player;

import com.destroystokyo.paper.profile.ProfileProperty;

import me.ruasus.lrcore.common.classes.CorePlayer;
import me.ruasus.lrcore.common.managers.CoreUtils;

public class BasePlayer extends CorePlayer<Player> {
  public BasePlayer(Player player) {
    super(player);
    setAvatar(CoreUtils.avatar(player.getUniqueId(), player.getPlayerProfile().getProperties().stream().filter(property -> property.getName().equals("textures")).map(ProfileProperty::getValue).findFirst().orElse(null)));
  }

  @Override
  public String getPing() {
    return formatPing(getSession().getPing());
  }

  @Override
  public String getName() {
    return getSession().getName();
  }

  @Override
  public String getWorld() {
    return getSession().getWorld().getName();
  }

  @Override
  public UUID getUUID() {
    return getSession().getUniqueId();
  }
}
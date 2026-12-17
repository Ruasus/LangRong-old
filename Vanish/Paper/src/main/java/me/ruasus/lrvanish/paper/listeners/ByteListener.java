package me.ruasus.lrvanish.paper.listeners;

import java.io.IOException;
import java.util.Set;

import org.bukkit.GameMode;
import org.bukkit.attribute.Attribute;
import org.bukkit.attribute.AttributeInstance;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Mob;
import org.bukkit.entity.Player;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import me.ruasus.lrcore.common.managers.CoreBAIS;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.listeners.BaseByteListener;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrvanish.common.api.enums.VanishPacket;
import me.ruasus.lrvanish.paper.managers.UtilsManager;

public class ByteListener extends BaseByteListener {
  private static final Set<PotionEffectType> clearEffects = Set.of(
    PotionEffectType.BLINDNESS,
    PotionEffectType.DARKNESS,
    PotionEffectType.HUNGER,
    PotionEffectType.LEVITATION,
    PotionEffectType.MINING_FATIGUE,
    PotionEffectType.NAUSEA,
    PotionEffectType.POISON,
    PotionEffectType.SLOWNESS,
    PotionEffectType.UNLUCK,
    PotionEffectType.WEAKNESS,
    PotionEffectType.WITHER
  );

  public ByteListener(BasePlugin plugin) {
    super(plugin);
  }

  @Override
  protected void onPacket(Player player, CoreBAIS in) throws IOException {
    switch (in.readEnum(VanishPacket.class)) {
      case SYNC -> {
        boolean vanished = in.readBoolean();
        BasePlayer lp = BaseCache.getPlayer(player);
        lp.setVanish(vanished);
        player.setAffectsSpawning(!vanished);
        player.setInvisible(vanished);
        player.setSilent(vanished);
        player.setSleepingIgnored(vanished);
        if (lp.authed())
          player.setInvulnerable(vanished);
        AttributeInstance transmit = player.getAttribute(Attribute.WAYPOINT_TRANSMIT_RANGE);
        if (transmit != null)
          transmit.setBaseValue(vanished ? 0 : transmit.getAttribute().getDefaultValue());
        if (vanished) {
          for (Entity e : player.getWorld().getEntities())
            if (e instanceof Mob mob && mob.getTarget() == player)
              mob.setTarget(null);
          player.setAllowFlight(true);
          player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0, false, false, false));
          clearEffects.forEach(player::removePotionEffect);
        } else {
          GameMode gm = player.getGameMode();
          if (gm == GameMode.SURVIVAL || gm == GameMode.ADVENTURE)
            player.setAllowFlight(false);
          PotionEffect nv = player.getPotionEffect(PotionEffectType.NIGHT_VISION);
          if (nv != null && (nv.isInfinite() || nv.getDuration() == PotionEffect.INFINITE_DURATION))
            player.removePotionEffect(PotionEffectType.NIGHT_VISION);
        }
        UtilsManager.refresh(plugin, player, lp);
      }
    }
  }
}
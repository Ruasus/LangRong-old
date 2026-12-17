package me.ruasus.lrvanish.paper.listeners;

import com.destroystokyo.paper.event.player.PlayerPostRespawnEvent;
import io.papermc.paper.event.entity.WardenAngerChangeEvent;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockReceiveGameEvent;
import org.bukkit.event.entity.EntityChangeBlockEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent;
import org.bukkit.event.entity.PlayerDeathEvent;
import org.bukkit.event.entity.EntityPotionEffectEvent.Cause;
import org.bukkit.event.player.PlayerAdvancementDoneEvent;
import org.bukkit.event.player.PlayerGameModeChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.raid.RaidTriggerEvent;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.listeners.BaseListener;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrvanish.paper.hooks.lrauth._LRAuth;
import me.ruasus.lrvanish.paper.managers.UtilsManager;

public class MainListener extends BaseListener {
  public MainListener(BasePlugin plugin) {
    super(plugin, new _LRAuth(plugin));
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onBlockReceiveGame(BlockReceiveGameEvent event) {
    if (event.getEntity() instanceof Player player && BaseCache.getPlayer(player).vanished() == Boolean.TRUE) {
      event.setCancelled(true);
    }
  }

  @EventHandler
  public void onEntityChangeBlock(EntityChangeBlockEvent event) {
    if (!(event.getEntity() instanceof Player player) || BaseCache.getPlayer(player).vanished() != Boolean.TRUE)
      return;
    switch (event.getBlock().getType()) {
      case FARMLAND -> {
        if (event.getTo() == Material.DIRT)
          event.setCancelled(true);
      } case TURTLE_EGG -> {
        if (event.getTo() == Material.AIR)
          event.setCancelled(true);
      } case BIG_DRIPLEAF -> event.setCancelled(true);
      default -> {}
    }
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onEntityPickupItem(EntityPickupItemEvent event) {
    if (event.getEntity() instanceof Player player && BaseCache.getPlayer(player).vanished() == Boolean.TRUE)
      event.setCancelled(true);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onEntityPotionEffect(EntityPotionEffectEvent event) {
    Cause cause = event.getCause();
    if (cause == EntityPotionEffectEvent.Cause.EXPIRATION || cause == EntityPotionEffectEvent.Cause.PLUGIN)
      return;
    if (event.getEntity() instanceof Player player && BaseCache.getPlayer(player).vanished() == Boolean.TRUE) {
      event.setCancelled(true);
    }
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerAdvancementDone(PlayerAdvancementDoneEvent event) {
    if (BaseCache.getPlayer(event.getPlayer()).vanished() == Boolean.TRUE)
      event.message(null);
  }

  @EventHandler(priority = EventPriority.LOWEST)
  public void onPlayerDeath(PlayerDeathEvent event) {
    if (BaseCache.getPlayer(event.getPlayer()).vanished() == Boolean.TRUE)
      event.deathMessage(null);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerGameModeChange(PlayerGameModeChangeEvent event) {
    Player player = event.getPlayer();
    if (BaseCache.getPlayer(player).vanished() != Boolean.TRUE)
      return;
    GameMode gm = event.getNewGameMode();
    if (gm == GameMode.SURVIVAL || gm == GameMode.ADVENTURE)
      Bukkit.getScheduler().runTask(plugin, () -> player.setAllowFlight(true));
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerInteract(PlayerInteractEvent event) {
    if (event.getAction() == Action.PHYSICAL && BaseCache.getPlayer(event.getPlayer()).vanished() == Boolean.TRUE)
      event.setCancelled(true);
  }

  @EventHandler(priority = EventPriority.LOWEST)
  public void onPlayerJoin(PlayerJoinEvent event) {
    event.joinMessage(null);
    Player player = event.getPlayer();
    UtilsManager.refresh(plugin, player, BaseCache.getPlayer(player));
  }

  @EventHandler(priority = EventPriority.LOWEST)
  public void onPlayerQuit(PlayerQuitEvent event) {
    event.quitMessage(null);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerPostRespawn(PlayerPostRespawnEvent event) {
    Player player = event.getPlayer();
    if (BaseCache.getPlayer(player).vanished() == Boolean.TRUE)
      player.addPotionEffect(new PotionEffect(PotionEffectType.NIGHT_VISION, PotionEffect.INFINITE_DURATION, 0, false, false, false));
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onRaidTrigger(RaidTriggerEvent event) {
    if (BaseCache.getPlayer(event.getPlayer()).vanished() == Boolean.TRUE)
      event.setCancelled(true);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onWardenAngerChange(WardenAngerChangeEvent event) {
    if (event.getTarget() instanceof Player player && BaseCache.getPlayer(player).vanished() == Boolean.TRUE)
      event.setCancelled(true);
  }
}
package me.ruasus.lrhub.paper.listeners;

import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.entity.Projectile;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;
import org.bukkit.Location;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.listeners.BaseListener;
import me.ruasus.lrhub.paper.managers.CacheManager;

public class MainListener extends BaseListener {
  public MainListener(BasePlugin plugin) {
    super(plugin);
  }

  private void cancelIf(String key, Player player, Cancellable event) {
    CacheManager.WorldDisabled cache = CacheManager.worldDisabled;
    if (cache.disabled().contains(key) && inWorld(cache, player) && !player.hasPermission("langrong.*"))
      event.setCancelled(true);
  }

  private void cancelIf(String key, Entity entity, Cancellable event) {
    if (entity instanceof Player player)
      cancelIf(key, player, event);
  }

  private boolean inWorld(CacheManager.WorldDisabled cache, Player player) {
    return cache.worlds().contains(player.getWorld().getName());
  }

  private void tp(Player player) {
    FileConfiguration config = plugin.configs.get("config");
    player.teleport(new Location(
      player.getWorld(),
      config.getDouble("spawn.x"),
      config.getDouble("spawn.y"),
      config.getDouble("spawn.z"),
      (float) config.getDouble("spawn.yaw"),
      (float) config.getDouble("spawn.pitch")
    ));
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onBlockBreak(BlockBreakEvent event) {
    cancelIf("block_break", event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onBlockPlace(BlockPlaceEvent event) {
    cancelIf("block_place", event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onEntityDamage(EntityDamageEvent event) {
    if (!(event instanceof EntityDamageByEntityEvent))
      cancelIf("damage", event.getEntity(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
    Entity damager = event.getDamager();
    if (damager instanceof Projectile projectile && projectile.getShooter() instanceof Entity shooter)
      damager = shooter;
    if (damager instanceof Player)
      cancelIf("damage", damager, event);
    else
      cancelIf("damage", event.getEntity(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onEntityPickupItem(EntityPickupItemEvent event) {
    cancelIf("pickup_item", event.getEntity(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onInventoryClick(InventoryClickEvent event) {
    cancelIf("inventory_click", event.getWhoClicked(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onInventoryDragEvent(InventoryDragEvent event) {
    cancelIf("inventory_drag", event.getWhoClicked(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerDropItem(PlayerDropItemEvent event) {
    cancelIf("drop_item", event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerInteract(PlayerInteractEvent event) {
    cancelIf("interact", event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
    cancelIf("interact_entity", event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
    cancelIf("item_consume", event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST)
  public void onPlayerJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    if (inWorld(CacheManager.worldDisabled, player))
      tp(player);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerMove(PlayerMoveEvent event) {
    Player player = event.getPlayer();
    if (event.getTo().getY() < player.getWorld().getMinHeight()) {
      if (inWorld(CacheManager.worldDisabled, player))
        tp(player);
    }
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerSwapHandItems(PlayerSwapHandItemsEvent event) {
    cancelIf("swap_hand_items", event.getPlayer(), event);
  }
}
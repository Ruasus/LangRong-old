package me.ruasus.lrauth.paper.listeners;

import io.papermc.paper.event.player.AsyncChatEvent;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.Cancellable;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.BlockPlaceEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.event.player.PlayerCommandPreprocessEvent;
import org.bukkit.event.player.PlayerDropItemEvent;
import org.bukkit.event.player.PlayerInteractEntityEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerItemConsumeEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.event.player.PlayerSwapHandItemsEvent;

import me.ruasus.lrauth.api.managers.Utils;
import me.ruasus.lrauth.paper.classes.PaperPlayerData;
import me.ruasus.lrauth.paper.managers.CacheManager;
import me.ruasus.lrauth.paper.managers.UtilsManager;
import me.ruasus.lrauth.paper.tasks.RequestTask;
import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.listeners.BaseListener;
import me.ruasus.lrcore.paper.managers.BaseCache;

public class MainListener extends BaseListener {
  public MainListener(BasePlugin plugin) {
    super(plugin);
  }

  private boolean isUnauth(Player player) {
    return !BaseCache.getPlayer(player).authed();
  }

  private boolean unauthCancel(Entity entity, Cancellable event) {
    if (entity instanceof Player player)
      return unauthCancel(player, event);
    return false;
  }

  private boolean unauthCancel(Player player, Cancellable event) {
    boolean u = isUnauth(player);
    if (u)
      event.setCancelled(true);
    return u;
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onAsyncChat(AsyncChatEvent event) {
    if (!BaseCache.getPlayer(event.getPlayer()).authed())
      event.setCancelled(true);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onBlockBreak(BlockBreakEvent event) {
    unauthCancel(event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onBlockPlace(BlockPlaceEvent event) {
    unauthCancel(event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onEntityDamageByEntity(EntityDamageByEntityEvent event) {
    if (!unauthCancel(event.getDamager(), event))
      unauthCancel(event.getEntity(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onEntityPickupItem(EntityPickupItemEvent event) {
    unauthCancel(event.getEntity(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onInventoryClick(InventoryClickEvent event) {
    unauthCancel(event.getWhoClicked(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onInventoryDragEvent(InventoryDragEvent event) {
    unauthCancel(event.getWhoClicked(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerCommandPreprocess(PlayerCommandPreprocessEvent event) {
    if (isUnauth(event.getPlayer()) && !Utils.getCommands().contains(CoreUtils.lower(event.getMessage().split(" ", 2)[0].substring(1))))
      event.setCancelled(true);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerDropItem(PlayerDropItemEvent event) {
    unauthCancel(event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerInteract(PlayerInteractEvent event) {
    unauthCancel(event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerInteractEntity(PlayerInteractEntityEvent event) {
    unauthCancel(event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerItemConsume(PlayerItemConsumeEvent event) {
    unauthCancel(event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST)
  public void onPlayerJoin(PlayerJoinEvent event) {
    Player player = event.getPlayer();
    CacheManager.putName(player.getName());
    if (LRProvider.get().proxy())
      return;
    UtilsManager.authChange(plugin, player, BaseCache.getPlayer(player), false);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerMove(PlayerMoveEvent event) {
    unauthCancel(event.getPlayer(), event);
  }

  @EventHandler(priority = EventPriority.LOWEST)
  public void onPlayerQuit(PlayerQuitEvent event) {
    BasePlayer lp = BaseCache.getPlayer(event.getPlayer());
    PaperPlayerData lpe = lp.extra(PaperPlayerData.class, PaperPlayerData::new);
    RequestTask.cancel(lpe.pending);
    if (lpe.password != null)
      CacheManager.putPassword(lp.getSession().getUniqueId(), lpe.password);
  }

  @EventHandler(priority = EventPriority.LOWEST, ignoreCancelled = true)
  public void onPlayerSwapHandItems(PlayerSwapHandItemsEvent event) {
    unauthCancel(event.getPlayer(), event);
  }
}
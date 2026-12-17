package me.ruasus.lrcore.velocity.hooks.skinsrestorer;

import com.velocitypowered.api.proxy.Player;
import net.skinsrestorer.api.SkinsRestorerProvider;
import net.skinsrestorer.api.event.SkinApplyEvent;

import me.ruasus.lrcore.common.hooks.Hook;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.velocity.BasePlugin;
import me.ruasus.lrcore.velocity.classes.BasePlayer;
import me.ruasus.lrcore.velocity.managers.BaseCache;

public class _SkinsRestorer extends Hook<BasePlugin> {
  public _SkinsRestorer(BasePlugin plugin) {
    super(plugin);
  }

  @Override
  public String getId() {
    return "skinsrestorer";
  }

  @Override
  public void enable() {
    SkinsRestorerProvider.get().getEventBus().subscribe(plugin, SkinApplyEvent.class, this::onSkinApply);
  }

  private void onSkinApply(SkinApplyEvent event) {
    if (event.isCancelled() || event.getProperty() == null)
      return;
    BasePlayer lp = BaseCache.getPlayer(event.getPlayer(Player.class));
    if (lp != null)
      lp.setAvatar(CoreUtils.avatar(lp.getSession().getUniqueId(), event.getProperty().getValue()));
  }
}
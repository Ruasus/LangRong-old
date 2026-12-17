package me.ruasus.lrdiscord.paper;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.listeners.BaseListener;
import me.ruasus.lrdiscord.common.utils.DiscordUtils;
import me.ruasus.lrdiscord.paper.commands.lrdiscordpaper.LRDiscordPaper;
import me.ruasus.lrdiscord.paper.hooks.lrcore._LRCore;
import me.ruasus.lrdiscord.paper.listeners.MainListener;
import me.ruasus.lrdiscord.paper.managers.ManagerRDBMS;
import me.ruasus.lrdiscord.paper.managers.WebhookManager;

public class Main extends BasePlugin {
  @Override
  public void onBat() {
    DiscordUtils.register(this);
    // Hooks
    new _LRCore(this).enable();
    // Commands
    new LRDiscordPaper(this);
  }

  @Override
  public void onReload() {
    ManagerRDBMS.reload();
  }

  @Override
  public void onReloaded() {
    WebhookManager.reload(this);
  }

  @Override
  public void onTat() {
    WebhookManager.close(this);
  }

  @Override
  public BaseListener getListener() {
    return new MainListener(this);
  }

  @Override
  public String[] extraYML() {
    return new String[]{"config.yml"};
  }
}
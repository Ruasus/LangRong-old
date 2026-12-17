package me.ruasus.lrhub.paper;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.listeners.BaseListener;
import me.ruasus.lrhub.paper.commands.lrhubpaper.LRHubPaper;
import me.ruasus.lrhub.paper.listeners.MainListener;
import me.ruasus.lrhub.paper.managers.CacheManager;

public class Main extends BasePlugin {
  @Override
  public void onBat() {
    // Commands
    new LRHubPaper(this);
  }

  @Override
  public void onReloaded() {
    CacheManager.reload(this);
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
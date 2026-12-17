package me.ruasus.lrvanish.paper;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.listeners.BaseByteListener;
import me.ruasus.lrcore.paper.listeners.BaseListener;
import me.ruasus.lrvanish.common.managers.VanishUtils;
import me.ruasus.lrvanish.paper.commands.lrvanishpaper.LRVanishPaper;
import me.ruasus.lrvanish.paper.listeners.ByteListener;
import me.ruasus.lrvanish.paper.listeners.MainListener;

public class Main extends BasePlugin {
  @Override
  public void onBat() {
    VanishUtils.registerPlaceholder(this);
    // Commands
    new LRVanishPaper(this);
  }

  @Override
  public BaseListener getListener() {
    return new MainListener(this);
  }

  @Override
  public BaseByteListener getByteListener() {
    return new ByteListener(this);
  }
}
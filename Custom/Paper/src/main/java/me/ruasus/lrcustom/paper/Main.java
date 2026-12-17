package me.ruasus.lrcustom.paper;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.listeners.BaseByteListener;
import me.ruasus.lrcore.paper.listeners.BaseListener;
import me.ruasus.lrcustom.paper.commands.lrcustompaper.LRCustomPaper;
import me.ruasus.lrcustom.paper.listeners.ByteListener;
import me.ruasus.lrcustom.paper.listeners.MainListener;

public class Main extends BasePlugin {
  @Override
  public void onBat() {
    // Commands
    new LRCustomPaper(this);
  }

  @Override
  public BaseByteListener getByteListener() {
    return new ByteListener(this);
  }

  @Override
  public BaseListener getListener() {
    return new MainListener(this);
  }

  @Override
  public boolean hasOutgoing() {
    return true;
  }
}
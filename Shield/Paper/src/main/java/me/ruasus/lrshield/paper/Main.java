package me.ruasus.lrshield.paper;

import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.listeners.BaseByteListener;
import me.ruasus.lrshield.paper.commands.lrshieldpaper.LRShieldPaper;
import me.ruasus.lrshield.paper.listeners.ByteListener;

public class Main extends BasePlugin {
  @Override
  public void onBat() {
    // Commands
    new LRShieldPaper(this);
  }

  @Override
  public BaseByteListener getByteListener() {
    return new ByteListener(this);
  }
}
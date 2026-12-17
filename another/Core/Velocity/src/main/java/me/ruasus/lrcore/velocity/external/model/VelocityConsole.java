package me.ruasus.lrcore.velocity.external.model;

import net.kyori.adventure.text.Component;
import me.ruasus.lrcore.common.external.model.AbsConsole;
import me.ruasus.lrcore.velocity.internal.plugin.CoreVelocity;

public class VelocityConsole extends AbsConsole<CoreVelocity> {
  public VelocityConsole(CoreVelocity plugin) {
    super(plugin);
  }

  @Override
  public void sendMessage(Component message) {
    getPlugin().getBootstrap().getProxy().sendMessage(message);
  }
}
package me.ruasus.lrauth.paper.classes;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import io.papermc.paper.threadedregions.scheduler.ScheduledTask;

public class PaperPlayerData {
  public final AtomicInteger attempts = new AtomicInteger();
  public final AtomicBoolean busy = new AtomicBoolean();
  public volatile String password;
  public ScheduledTask pending;
}
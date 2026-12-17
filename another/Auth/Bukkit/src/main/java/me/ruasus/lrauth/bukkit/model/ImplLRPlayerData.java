package me.ruasus.lrauth.bukkit.model;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

import me.ruasus.lrauth.common.model.AbsLRPlayerData;

public class ImplLRPlayerData extends AbsLRPlayerData {
  private final AtomicInteger attempts = new AtomicInteger();
  private final AtomicBoolean busy = new AtomicBoolean();

  public int nextAttempt() {
    return attempts.getAndIncrement();
  }

  public void resetAttempts() {
    attempts.set(0);
  }

  public boolean tryAcquire() {
    return busy.compareAndSet(false, true);
  }

  public void release() {
    busy.set(false);
  }
}
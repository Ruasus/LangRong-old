package me.ruasus.lrauth.paper;

import java.util.Map;
import java.util.Set;

import org.apache.logging.log4j.core.Logger;
import org.apache.logging.log4j.LogManager;

import me.ruasus.lrauth.common.managers.AuthUtils;
import me.ruasus.lrauth.paper.commands.changepassword.ChangePassword;
import me.ruasus.lrauth.paper.commands.login.Login;
import me.ruasus.lrauth.paper.commands.logout.Logout;
import me.ruasus.lrauth.paper.commands.lrauthpaper.LRAuthPaper;
import me.ruasus.lrauth.paper.commands.register.Register;
import me.ruasus.lrauth.paper.commands.unregister.Unregister;
import me.ruasus.lrauth.paper.filters.MainFilter;
import me.ruasus.lrauth.paper.listeners.ByteListener;
import me.ruasus.lrauth.paper.listeners.MainListener;
import me.ruasus.lrauth.paper.managers.CacheManager;
import me.ruasus.lrauth.paper.managers.UtilsManager;
import me.ruasus.lrauth.paper.managers.RDBMSManager;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.listeners.BaseByteListener;
import me.ruasus.lrcore.paper.listeners.BaseListener;

public class Main extends BasePlugin {
  private MainFilter filter;

  @Override
  public void onBat() {
    CoreUtils.core().authRequested(true);
    AuthUtils.registerPlaceholder(this);
    CacheManager.enable(this);
    // Filters
    filter = new MainFilter();
    ((Logger) LogManager.getRootLogger()).addFilter(filter);
    // Commands
    new ChangePassword(this);
    new Login(this);
    new Logout(this);
    new LRAuthPaper(this);
    new Register(this);
    new Unregister(this);
  }

  @Override
  public void onReloaded() {
    boolean changed = RDBMSManager.reload(this);
    CacheManager.reload(this, changed);
    if (changed)
      UtilsManager.resetAuth(this);
  }

  @Override
  public void onTat() {
    CoreUtils.core().authRequested(false);
    ((Logger) LogManager.getRootLogger()).getContext().getConfiguration().removeFilter(filter);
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

  @Override
  public Map<String, Set<String>> enums(String file) {
    return file.equals("config.yml") ? Map.of("hash", Set.of("NONE", "SHA-256", "BCRYPT")) : null;
  }

  @Override
  public String[] extraYML() {
    return new String[]{"config.yml"};
  }
}
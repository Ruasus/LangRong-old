package me.ruasus.lrauth.paper.managers;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import at.favre.lib.crypto.bcrypt.BCrypt;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;

import me.ruasus.lrauth.api.events.players.LRPlayerAuthChangedEvent;
import me.ruasus.lrauth.common.api.enums.AuthPacket;
import me.ruasus.lrauth.common.events.players.BaseLRPlayerAuthChangedEvent;
import me.ruasus.lrauth.paper.classes.PaperPlayerData;
import me.ruasus.lrauth.paper.tasks.JoinTask;
import me.ruasus.lrauth.paper.tasks.RequestTask;
import me.ruasus.lrcore.api.LRProvider;
import me.ruasus.lrcore.common.managers.CoreUtils;
import me.ruasus.lrcore.paper.BasePlugin;
import me.ruasus.lrcore.paper.classes.BasePlayer;
import me.ruasus.lrcore.paper.managers.BaseCache;
import me.ruasus.lrcore.paper.managers.BaseMessage;
import me.ruasus.lrcore.paper.managers.BaseYML;

public class UtilsManager {
  public static void authChange(BasePlugin plugin, Player player, BasePlayer lp, boolean auth) {
    authChange(plugin, player, lp, lp.extra(PaperPlayerData.class, PaperPlayerData::new), auth);
  }

  public static void authChange(BasePlugin plugin, Player player, BasePlayer lp, PaperPlayerData lpe, boolean auth) {
    if (auth) {
      lpe.attempts.set(0);
      RequestTask.cancel(lpe.pending);
    } else
      JoinTask.run(plugin, player, lp, true);
    lp.setAuth(auth);
    if (lp.vanished() != Boolean.TRUE)
      player.setInvulnerable(!auth);
    CoreUtils.post(LRPlayerAuthChangedEvent.class, () -> new BaseLRPlayerAuthChangedEvent(lp));
    if (LRProvider.get().proxy())
      plugin.send(player, AuthPacket.CHANGE, auth);
  }

  public static void loggedIn(BasePlugin plugin, Player player, BasePlayer lp, String path) {
    authChange(plugin, player, lp, true);
    BaseMessage.sendTitle(plugin, player, "sender.title." + path);
  }

  public static String hash(BasePlugin plugin, String password) {
    switch (CoreUtils.lower(BaseYML.getString(plugin, "config", "hash"))) {
      case "BCRYPT" -> {
        return BCrypt.withDefaults().hashToString(12, password.toCharArray());
      }
      case "SHA-256" -> {
        try {
          return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
          throw new IllegalStateException(e);
        }
      }
      default -> {
        return password;
      }
    }
  }

  public static boolean verify(BasePlugin plugin, String password, String hashed) {
    if (CoreUtils.upper(BaseYML.getString(plugin, "config", "hash")).equals("BCRYPT"))
      return BCrypt.verifyer().verify(password.toCharArray(), hashed).verified;
    return MessageDigest.isEqual(hash(plugin, password).getBytes(StandardCharsets.UTF_8), hashed.getBytes(StandardCharsets.UTF_8));
  }

  public static void resetAuth(BasePlugin plugin) {
    for (Player player : Bukkit.getOnlinePlayers()) {
      BasePlayer lp = BaseCache.getPlayer(player);
      if (lp == null)
        continue;
      PaperPlayerData lpe = lp.extra(PaperPlayerData.class, PaperPlayerData::new);
      RequestTask.cancel(lpe.pending);
      lpe.password = null;
      lpe.attempts.set(0);
      lpe.busy.set(false);
      authChange(plugin, player, lp, lpe, false);
    }
  }
}
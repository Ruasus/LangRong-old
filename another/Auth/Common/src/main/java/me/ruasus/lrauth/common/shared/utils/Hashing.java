package me.ruasus.lrauth.common.shared.utils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

import at.favre.lib.crypto.bcrypt.BCrypt;
import me.ruasus.lrcore.common.external.utils.Strings;

public final class Hashing {
  public static String hash(final String algorithm, final String password) {
    switch (Strings.upper(algorithm)) {
      case "BCRYPT" -> {
        return BCrypt.withDefaults().hashToString(12, password.toCharArray());
      } case "NONE" -> {
        return password;
      } case "SHA-256" -> {
        try {
          return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(password.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
          throw new IllegalStateException(e);
        }
      } default -> throw new IllegalArgumentException("Unsupported hash algorithm: " + algorithm);
    }
  }

  public static boolean verify(final String algorithm, final String password, final String hashed) {
    if (Strings.upper(algorithm).equals("BCRYPT"))
      return BCrypt.verifyer().verify(password.toCharArray(), hashed).verified;
    return MessageDigest.isEqual(hash(algorithm, password).getBytes(StandardCharsets.UTF_8), hashed.getBytes(StandardCharsets.UTF_8));
  }
}
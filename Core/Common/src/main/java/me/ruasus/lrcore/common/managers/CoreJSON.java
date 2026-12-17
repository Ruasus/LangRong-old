package me.ruasus.lrcore.common.managers;

import java.io.IOException;
import java.io.InputStream;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

public final class CoreJSON {
  private static void copy(final URL resource, final Path file) throws IOException {
    if (resource == null)
      return;
    Files.createDirectories(file.getParent());
    try (InputStream in = resource.openStream()) {
      Files.copy(in, file);
    }
  }

  private static JsonObject parse(final Path file) throws IOException {
    try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
      return JsonParser.parseReader(reader).getAsJsonObject();
    }
  }

  public static JsonObject load(final Path file, final URL resource) {
    try {
      if (Files.notExists(file))
        copy(resource, file);
      if (Files.notExists(file))
        return new JsonObject();
      try {
        return parse(file);
      } catch (JsonParseException | IllegalStateException e) {
        CoreYML.backup(file, "broken", true);
        if (resource == null)
          return new JsonObject();
        copy(resource, file);
        return parse(file);
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
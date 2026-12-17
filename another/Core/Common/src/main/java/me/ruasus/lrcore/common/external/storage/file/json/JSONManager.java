package me.ruasus.lrcore.common.external.storage.file.json;

import java.io.IOException;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;

import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.storage.file.AbsFileManager;
import me.ruasus.lrcore.common.external.storage.file.SyncResult;

public final class JSONManager extends AbsFileManager {
  public JSONManager(final PureLRPlugin<?> plugin) {
    super(plugin);
  }

  @Override
  public String getExtension() {
    return ".json";
  }

  public static JsonElement node(final JsonObject root, final String path) {
    JsonElement node = root;
    for (final String part : path.split("\\.")) {
      if (!(node instanceof JsonObject object) || !object.has(part))
        return null;
      node = object.get(part);
    }
    return node;
  }

  public static String scalar(final JsonObject root, final String path) {
    return node(root, path) instanceof JsonPrimitive primitive ? primitive.getAsString() : null;
  }

  public JsonElement node(final String name, final String path) {
    return node(root(name), path);
  }

  public String scalar(final String name, final String path) {
    return scalar(root(name), path);
  }

  public void set(final String name, final String path, final Object value) {
    final String[] parts = path.split("\\.");
    JsonObject parent = root(name);
    for (int i = 0; i < parts.length - 1; i++)
      parent = child(parent, parts[i]);
    parent.add(parts[parts.length - 1], toElement(value));
    save(name);
  }

  @Override
  protected JsonObject parse(final Reader reader) {
    try (JsonReader json = new JsonReader(reader)) {
      final JsonElement root = readElement(json);
      if (json.peek() != JsonToken.END_DOCUMENT)
        return null;
      return root instanceof JsonObject object ? object : null;
    } catch (IOException | JsonSyntaxException | IllegalStateException | NumberFormatException e) {
      return null;
    }
  }

  @Override
  protected SyncResult sync(final String name, final Object template, final Object user) {
    final Set<String> dynamic = getPlugin().provideDynamicKeys() == null ? null : getPlugin().provideDynamicKeys().get(name);
    final Map<String, Predicate<Object>> constraints = getPlugin().provideKeyConstrains() == null ? null : getPlugin().provideKeyConstrains().get(name);
    final List<String> added = new ArrayList<>();
    final List<String> resets = new ArrayList<>();
    sync("", (JsonObject) template, (JsonObject) user, dynamic, constraints, added, resets);
    return new SyncResult(added, resets);
  }

  @Override
  protected void write(final Path file, final Object root) {
    if (!(root instanceof JsonObject object))
      throw new IllegalArgumentException("Invalid JSON object.");
    try {
      final Path parent = file.getParent();
      if (parent != null)
        Files.createDirectories(parent);
      try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
        gson().toJson(object, writer);
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private void sync(final String prefix, final JsonObject template, final JsonObject user, final Set<String> dynamic, final Map<String, Predicate<Object>> constraints, final List<String> added, final List<String> resets) {
    for (final Map.Entry<String, JsonElement> def : template.entrySet()) {
      final String name = def.getKey();
      final String path = prefix.isEmpty() ? name : prefix + "." + name;
      if (!user.has(name)) {
        boolean skipped = false;
        if (dynamic != null)
          for (final String item : dynamic)
            if (item.isEmpty() || path.equals(item) || path.startsWith(item + ".")) {
              skipped = true;
              break;
            }
        if (skipped)
          continue;
        user.add(name, def.getValue());
        added.add(path);
        continue;
      }
      final JsonElement defValue = def.getValue();
      final JsonElement curValue = user.get(name);
      if (defValue instanceof JsonObject child && curValue instanceof JsonObject target) {
        sync(path, child, target, dynamic, constraints, added, resets);
        continue;
      }
      final boolean compatible;
      if (defValue instanceof JsonObject)
        compatible = curValue instanceof JsonObject;
      else if (defValue instanceof JsonArray expected && curValue instanceof JsonArray actual)
        compatible = expected.isEmpty() || actual.isEmpty() || kind(expected.get(0)) == kind(actual.get(0));
      else
        compatible = kind(defValue) == kind(curValue);
      final Predicate<Object> constraint = constraints == null ? null : constraints.get(path);
      final boolean invalid = compatible && constraint != null && curValue instanceof JsonPrimitive primitive && !constraint.test(scalarValue(primitive));
      if (!compatible || invalid) {
        user.add(name, defValue);
        resets.add(path);
      }
    }
  }

  private JsonObject root(final String name) {
    if (!(get(name) instanceof JsonObject root))
      throw new IllegalStateException("Not loaded: " + name);
    return root;
  }

  private static JsonObject child(final JsonObject parent, final String key) {
    if (parent.get(key) instanceof JsonObject object)
      return object;
    final JsonObject created = new JsonObject();
    parent.add(key, created);
    return created;
  }

  private static JsonElement toElement(final Object value) {
    if (value instanceof List<?> list) {
      final JsonArray array = new JsonArray();
      for (final Object element : list)
        array.add(toElement(element));
      return array;
    }
    if (value == null)
      return JsonNull.INSTANCE;
    if (value instanceof String string)
      return new JsonPrimitive(string);
    if (value instanceof Boolean bool)
      return new JsonPrimitive(bool);
    if (value instanceof Number number)
      return new JsonPrimitive(number);
    throw new IllegalArgumentException("Unsupported value type: " + value.getClass());
  }

  private static JsonElement readElement(final JsonReader json) throws IOException {
    return switch (json.peek()) {
      case BEGIN_OBJECT -> {
        final JsonObject object = new JsonObject();
        final Set<String> keys = new HashSet<>();
        json.beginObject();
        while (json.hasNext()) {
          final String name = json.nextName();
          if (!keys.add(name))
            throw new JsonSyntaxException("Duplicate key: " + name);
          object.add(name, readElement(json));
        }
        json.endObject();
        yield object;
      }
      case BEGIN_ARRAY -> {
        final JsonArray array = new JsonArray();
        json.beginArray();
        while (json.hasNext())
          array.add(readElement(json));
        json.endArray();
        yield array;
      }
      case STRING -> new JsonPrimitive(json.nextString());
      case NUMBER -> {
        final String raw = json.nextString();
        yield raw.indexOf('.') >= 0 || raw.indexOf('e') >= 0 || raw.indexOf('E') >= 0 ? new JsonPrimitive(Double.parseDouble(raw)) : new JsonPrimitive(Long.parseLong(raw));
      }
      case BOOLEAN -> new JsonPrimitive(json.nextBoolean());
      case NULL -> {
        json.nextNull();
        yield JsonNull.INSTANCE;
      }
      default -> throw new JsonSyntaxException("Unexpected token: " + json.peek());
    };
  }

  private static Kind kind(final JsonElement element) {
    if (element instanceof JsonObject)
      return Kind.OBJECT;
    if (element instanceof JsonArray)
      return Kind.ARRAY;
    if (element instanceof JsonNull)
      return Kind.NULL;
    final JsonPrimitive primitive = element.getAsJsonPrimitive();
    if (primitive.isString())
      return Kind.STRING;
    if (primitive.isBoolean())
      return Kind.BOOLEAN;
    return primitive.getAsNumber() instanceof Long ? Kind.INT : Kind.FLOAT;
  }

  private static Object scalarValue(final JsonPrimitive primitive) {
    if (primitive.isBoolean())
      return primitive.getAsBoolean();
    if (primitive.isNumber())
      return primitive.getAsNumber();
    return primitive.getAsString();
  }

  private static Gson gson() {
    return new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
  }

  private enum Kind {
    OBJECT,
    ARRAY,
    STRING,
    INT,
    FLOAT,
    BOOLEAN,
    NULL
  }
}
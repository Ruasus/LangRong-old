package me.ruasus.lrcore.common.external.storage.file;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Stream;

import me.ruasus.lrcore.common.external.model.manager.MapManager;
import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;

public abstract class AbsFileManager extends MapManager<String, Object> {
  private final PureLRPlugin<?> plugin;

  public AbsFileManager(final PureLRPlugin<?> plugin) {
    this.plugin = plugin;
  }

  public abstract String getExtension();

  public final Object reload(final String name) {
    final String fileName = name + getExtension();
    try (InputStream resource = getPlugin().getBootstrap().getResourceStream(fileName)) {
      if (resource == null)
        return null;
      final Object template = parse(new InputStreamReader(resource, StandardCharsets.UTF_8));
      if (template == null)
        throw new IllegalStateException("Invalid bundled template: " + fileName);
      final Path file = getPlugin().getBootstrap().getDataDirectory().resolve(fileName);
      Object user = Files.exists(file) ? read(file) : null;
      if (user == null) {
        if (Files.exists(file)) {
          Backup.migrate(file, "broken");
          getPlugin().getBootstrap().getPluginLogger().severe("Corrupted " + fileName + " backed up and reset: " + file);
        }
        if (!getPlugin().saveResourceStream(fileName, file))
          throw new IllegalStateException("Missing bundled resource: " + fileName);
        user = read(file);
      }
      final SyncResult result = sync(name, template, user);
      if (result.dirty()) {
        write(file, user);
        for (final String path : result.added())
          getPlugin().getBootstrap().getPluginLogger().info("Added missing key \"" + path + "\" in " + fileName);
        for (final String path : result.resets())
          getPlugin().getBootstrap().getPluginLogger().warn("Reset invalid key \"" + path + "\" in " + fileName);
      }
      put(name, user);
      return user;
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public final void reloadAll() {
    final Set<String> names = new HashSet<>();
    final String[] resources = getPlugin().provideResources();
    if (resources != null)
      names.addAll(Arrays.asList(resources));
    final String[] defaults = provideDefaultResources();
    if (defaults != null)
      names.addAll(Arrays.asList(defaults));
    for (final String name : names)
      if (name.endsWith(getExtension()))
        reload(name.substring(0, name.length() - getExtension().length()));
  }

  public final void loadAll(final String directory) {
    final Path base = getPlugin().getBootstrap().getDataDirectory().resolve(directory);
    if (!Files.exists(base))
      return;
    final Map<String, Object> loaded = new HashMap<>();
    loadDirectory(base, directory.isEmpty() ? "" : directory + "/", loaded);
    putAll(loaded);
  }

  public final void save(final String name) {
    final Object root = get(name);
    if (root == null)
      throw new IllegalStateException("Not loaded: " + name);
    write(getPlugin().getBootstrap().getDataDirectory().resolve(name + getExtension()), root);
  }

  protected final PureLRPlugin<?> getPlugin() {
    return this.plugin;
  }

  protected String[] provideDefaultResources() {
    return null;
  }

  protected abstract Object parse(Reader reader);

  protected abstract SyncResult sync(String name, Object template, Object user);

  protected abstract void write(Path file, Object root);

  private void loadDirectory(final Path directory, final String prefix, final Map<String, Object> loaded) {
    final List<Path> children;
    try (Stream<Path> stream = Files.list(directory)) {
      children = stream.toList();
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    for (final Path child : children) {
      final String name = prefix + child.getFileName();
      if (Files.isDirectory(child)) {
        loadDirectory(child, name + "/", loaded);
        continue;
      }
      if (!name.endsWith(getExtension()))
        continue;
      final Object node = read(child);
      if (node == null) {
        try {
          Backup.migrate(child, "broken");
        } catch (IOException e) {
          throw new UncheckedIOException(e);
        }
        getPlugin().getBootstrap().getPluginLogger().severe("Corrupted " + getExtension() + " backed up and skipped: " + child);
        continue;
      }
      loaded.put(name.substring(0, name.length() - getExtension().length()), node);
    }
  }

  private Object read(final Path file) {
    try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
      return parse(reader);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }
}
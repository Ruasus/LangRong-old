package me.ruasus.lrcore.common.external.plugin;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

import me.ruasus.lrcore.common.external.event.AbsEventBus;
import me.ruasus.lrcore.common.external.plugin.bootstrap.LRPluginBootstrap;
import me.ruasus.lrcore.common.external.storage.file.json.JSONManager;
import me.ruasus.lrcore.common.external.storage.file.yaml.YAMLManager;

public abstract class PureLRPlugin<B extends LRPluginBootstrap> implements LRPlugin {
  private final B bootstrap;
  private JSONManager jsonManager;
  private YAMLManager yamlManager;

  protected PureLRPlugin(B bootstrap) {
    this.bootstrap = bootstrap;
  }

  @Override
  public final B getBootstrap() {
    return this.bootstrap;
  }

  @Override
  public final String getAuthor() {
    return "Ruasus";
  }

  public final void load() {
    this.jsonManager = new JSONManager(this);
    this.yamlManager = new YAMLManager(this);
    this.jsonManager.reloadAll();
    this.yamlManager.reloadAll();
    onPreLoad();
    onPostLoad();
  }

  public void onPreLoad() {}

  public void onPostLoad() {}

  public final void enable() {
    onPreEnable();
    onPostEnable();
  }

  public void onPreEnable() {}

  public void onPostEnable() {}

  public final void reload() {
    onPreReload();
    this.jsonManager.reloadAll();
    this.yamlManager.reloadAll();
    onPostReload();
  }

  public void onPreReload() {}

  public void onPostReload() {}

  public final void disable() {
    onPreDisable();
    onPostDisable();
    this.jsonManager = null;
    this.yamlManager = null;
  }

  public void onPreDisable() {}

  public void onPostDisable() {}

  public String[] provideResources() {
    return null;
  }

  /**
   * Provides dynamically allowed key paths for each config file.
   * Using file name as map keys, set of path (using {@code .} as separator) as values.
   *
   * @return map of allowed dynamic key paths per file, or {@code null} if none
   */
  public Map<String, Set<String>> provideDynamicKeys() {
    return null;
  }

  /**
   * Provides value constraints for key paths in each config file.
   * Using file name as map keys, and key path (using {@code .} as separator) mapped to predicate as values.
   *
   * @return map of key path constraints per file, or {@code null} if none
   */
  public Map<String, Map<String, Predicate<Object>>> provideKeyConstrains() {
    return null;
  }

  public boolean saveResourceStream(String name, Path file) {
    try (InputStream in = this.getBootstrap().getResourceStream(name)) {
      if (in == null)
        return false;
      Files.createDirectories(file.getParent());
      Files.copy(in, file);
      return true;
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  public final JSONManager getJSONManager() {
    return jsonManager;
  }

  public final YAMLManager getYAMLManager() {
    return yamlManager;
  }

  protected abstract AbsEventBus<?, ?> provideEventBus();
}
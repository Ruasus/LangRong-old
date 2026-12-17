package me.ruasus.lrcore.common.external.storage.file.yaml;

import java.io.IOException;
import java.io.Reader;
import java.io.StringReader;
import java.io.StringWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;
import org.yaml.snakeyaml.error.YAMLException;
import org.yaml.snakeyaml.events.AliasEvent;
import org.yaml.snakeyaml.events.Event;
import org.yaml.snakeyaml.events.NodeEvent;
import org.yaml.snakeyaml.nodes.MappingNode;
import org.yaml.snakeyaml.nodes.Node;
import org.yaml.snakeyaml.nodes.NodeTuple;
import org.yaml.snakeyaml.nodes.ScalarNode;
import org.yaml.snakeyaml.nodes.SequenceNode;
import org.yaml.snakeyaml.nodes.Tag;
import org.yaml.snakeyaml.representer.Representer;

import me.ruasus.lrcore.common.external.plugin.PureLRPlugin;
import me.ruasus.lrcore.common.external.storage.file.AbsFileManager;
import me.ruasus.lrcore.common.external.storage.file.SyncResult;

public final class YAMLManager extends AbsFileManager {
  private static final Pattern DECIMAL = Pattern.compile("-?(0|[1-9][0-9]*)\\.[0-9]+");
  private static final Pattern INTEGER = Pattern.compile("-?(0|[1-9][0-9]*)");

  public YAMLManager(final PureLRPlugin<?> plugin) {
    super(plugin);
  }

  @Override
  public String getExtension() {
    return ".yml";
  }

  public static Node node(final MappingNode root, final String path) {
    Node node = root;
    for (final String part : path.split("\\.")) {
      if (!(node instanceof MappingNode mapping))
        return null;
      Node next = null;
      for (final NodeTuple tuple : mapping.getValue())
        if (key(tuple).equals(part)) {
          next = tuple.getValueNode();
          break;
        }
      if (next == null)
        return null;
      node = next;
    }
    return node;
  }

  public static String scalar(final MappingNode root, final String path) {
    return node(root, path) instanceof ScalarNode scalar ? scalar.getValue() : null;
  }

  public Node node(final String name, final String path) {
    return node(root(name), path);
  }

  public String scalar(final String name, final String path) {
    return scalar(root(name), path);
  }

  public void set(final String name, final String path, final Object value) {
    final String[] parts = path.split("\\.");
    MappingNode parent = root(name);
    for (int i = 0; i < parts.length - 1; i++)
      parent = child(parent, parts[i]);
    set(parent, parts[parts.length - 1], toNode(value));
    save(name);
  }

  @Override
  protected MappingNode parse(final Reader reader) {
    final StringWriter content = new StringWriter();
    try {
      reader.transferTo(content);
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
    final String source = content.toString();
    final Yaml yaml = yaml();
    try {
      for (final Event event : yaml.parse(new StringReader(source))) {
        if (event instanceof AliasEvent)
          return null;
        if (event instanceof NodeEvent node && node.getAnchor() != null)
          return null;
      }
      final Iterator<Node> documents = yaml.composeAll(new StringReader(source)).iterator();
      if (!documents.hasNext())
        return null;
      final Node root = documents.next();
      if (documents.hasNext() || !(root instanceof MappingNode mapping))
        return null;
      return valid(mapping) ? mapping : null;
    } catch (YAMLException | IllegalArgumentException e) {
      return null;
    }
  }

  @Override
  protected SyncResult sync(final String name, final Object template, final Object user) {
    final Set<String> dynamic = getPlugin().provideDynamicKeys() == null ? null : getPlugin().provideDynamicKeys().get(name);
    final Map<String, Predicate<Object>> constraints = getPlugin().provideKeyConstrains() == null ? null : getPlugin().provideKeyConstrains().get(name);
    final List<String> added = new ArrayList<>();
    final List<String> resets = new ArrayList<>();
    sync("", (MappingNode) template, (MappingNode) user, dynamic, constraints, added, resets);
    return new SyncResult(added, resets);
  }

  @Override
  protected void write(final Path file, final Object root) {
    if (!(root instanceof MappingNode mapping) || !valid(mapping))
      throw new IllegalArgumentException("Invalid LRYAML mapping.");
    try {
      final Path parent = file.getParent();
      if (parent != null)
        Files.createDirectories(parent);
      try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
        yaml().serialize(mapping, writer);
      }
    } catch (IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  @Override
  protected String[] provideDefaultResources() {
    return new String[]{"message.yml"};
  }

  private void sync(final String prefix, final MappingNode template, final MappingNode user, final Set<String> dynamic, final Map<String, Predicate<Object>> constraints, final List<String> added, final List<String> resets) {
    final List<NodeTuple> merged = new ArrayList<>(user.getValue());
    final Map<String, Integer> indexes = new HashMap<>();
    for (int i = 0; i < merged.size(); i++)
      indexes.put(key(merged.get(i)), i);
    for (final NodeTuple def : template.getValue()) {
      final String name = key(def);
      final String path = prefix.isEmpty() ? name : prefix + "." + name;
      final Integer index = indexes.get(name);
      if (index == null) {
        boolean skipped = false;
        if (dynamic != null)
          for (final String item : dynamic)
            if (item.isEmpty() || path.equals(item) || path.startsWith(item + ".")) {
              skipped = true;
              break;
            }
        if (skipped)
          continue;
        merged.add(def);
        indexes.put(name, merged.size() - 1);
        added.add(path);
        continue;
      }
      final NodeTuple cur = merged.get(index);
      final Node defValue = def.getValueNode();
      final Node curValue = cur.getValueNode();
      if (defValue instanceof MappingNode child && curValue instanceof MappingNode target) {
        sync(path, child, target, dynamic, constraints, added, resets);
        continue;
      }
      final boolean compatible;
      if (defValue instanceof MappingNode)
        compatible = curValue instanceof MappingNode;
      else if (defValue instanceof ScalarNode expected && curValue instanceof ScalarNode actual)
        compatible = expected.getTag().equals(actual.getTag());
      else if (defValue instanceof SequenceNode expected && curValue instanceof SequenceNode actual)
        compatible = expected.getValue().isEmpty() || actual.getValue().isEmpty() || expected.getValue().getFirst().getTag().equals(actual.getValue().getFirst().getTag());
      else
        compatible = false;
      final Predicate<Object> constraint = constraints == null ? null : constraints.get(path);
      final boolean invalid = compatible && constraint != null && curValue instanceof ScalarNode scalar && !constraint.test(scalarValue(scalar));
      if (!compatible || invalid) {
        merged.set(index, new NodeTuple(cur.getKeyNode(), defValue));
        resets.add(path);
      }
    }
    user.setValue(merged);
  }

  private MappingNode root(final String name) {
    if (!(get(name) instanceof MappingNode root))
      throw new IllegalStateException("Not loaded: " + name);
    return root;
  }

  private static MappingNode child(final MappingNode parent, final String key) {
    for (final NodeTuple tuple : parent.getValue())
      if (key(tuple).equals(key) && tuple.getValueNode() instanceof MappingNode mapping)
        return mapping;
    final MappingNode created = new MappingNode(Tag.MAP, new ArrayList<>(), DumperOptions.FlowStyle.BLOCK);
    final List<NodeTuple> merged = new ArrayList<>(parent.getValue());
    merged.add(new NodeTuple(new ScalarNode(Tag.STR, true, key, null, null, DumperOptions.ScalarStyle.DOUBLE_QUOTED), created));
    parent.setValue(merged);
    return created;
  }

  private static void set(final MappingNode parent, final String key, final Node value) {
    final List<NodeTuple> merged = new ArrayList<>(parent.getValue());
    for (int i = 0; i < merged.size(); i++)
      if (key(merged.get(i)).equals(key)) {
        merged.set(i, new NodeTuple(merged.get(i).getKeyNode(), value));
        parent.setValue(merged);
        return;
      }
    merged.add(new NodeTuple(new ScalarNode(Tag.STR, true, key, null, null, DumperOptions.ScalarStyle.DOUBLE_QUOTED), value));
    parent.setValue(merged);
  }

  private static Node toNode(final Object value) {
    if (value instanceof List<?> list) {
      final List<Node> elements = new ArrayList<>();
      for (final Object element : list)
        elements.add(toScalarNode(element));
      return new SequenceNode(Tag.SEQ, elements, DumperOptions.FlowStyle.BLOCK);
    }
    return toScalarNode(value);
  }

  private static ScalarNode toScalarNode(final Object value) {
    if (value instanceof String string)
      return new ScalarNode(Tag.STR, true, string, null, null, DumperOptions.ScalarStyle.DOUBLE_QUOTED);
    if (value instanceof Boolean bool)
      return new ScalarNode(Tag.BOOL, true, bool.toString(), null, null, DumperOptions.ScalarStyle.PLAIN);
    if (value instanceof Double || value instanceof Float)
      return new ScalarNode(Tag.FLOAT, true, value.toString(), null, null, DumperOptions.ScalarStyle.PLAIN);
    if (value instanceof Number number)
      return new ScalarNode(Tag.INT, true, number.toString(), null, null, DumperOptions.ScalarStyle.PLAIN);
    throw new IllegalArgumentException("Unsupported value type: " + value.getClass());
  }

  private static String key(final NodeTuple tuple) {
    return ((ScalarNode) tuple.getKeyNode()).getValue();
  }

  private static boolean valid(final MappingNode root) {
    return root != null && valid(root, new IdentityHashMap<>());
  }

  private static boolean valid(final Node node, final IdentityHashMap<Node, Boolean> visited) {
    if (visited.put(node, Boolean.TRUE) != null)
      return false;
    if (node instanceof MappingNode mapping) {
      if (mapping.getFlowStyle() != DumperOptions.FlowStyle.BLOCK)
        return false;
      final Set<String> keys = new HashSet<>();
      for (final NodeTuple tuple : mapping.getValue())
        if (!(tuple.getKeyNode() instanceof ScalarNode key) || !key.getTag().equals(Tag.STR) || !keys.add(key.getValue()) || !valid(tuple.getValueNode(), visited))
          return false;
      return true;
    }
    if (node instanceof SequenceNode sequence) {
      if (sequence.getFlowStyle() != DumperOptions.FlowStyle.BLOCK)
        return false;
      Tag elementTag = null;
      for (final Node element : sequence.getValue()) {
        if (!(element instanceof ScalarNode scalar) || !validScalar(scalar) || visited.put(element, Boolean.TRUE) != null)
          return false;
        if (elementTag == null)
          elementTag = scalar.getTag();
        else if (!elementTag.equals(scalar.getTag()))
          return false;
      }
      return true;
    }
    return node instanceof ScalarNode scalar && validScalar(scalar);
  }

  private static boolean validScalar(final ScalarNode scalar) {
    final String value = scalar.getValue();
    final Tag tag = scalar.getTag();
    if (tag.equals(Tag.STR))
      return scalar.getScalarStyle() == DumperOptions.ScalarStyle.DOUBLE_QUOTED;
    if (tag.equals(Tag.INT)) {
      if (!INTEGER.matcher(value).matches())
        return false;
      try {
        Long.parseLong(value);
        return true;
      } catch (NumberFormatException e) {
        return false;
      }
    }
    if (tag.equals(Tag.FLOAT)) {
      if (!DECIMAL.matcher(value).matches())
        return false;
      try {
        return Double.isFinite(Double.parseDouble(value));
      } catch (NumberFormatException e) {
        return false;
      }
    }
    return tag.equals(Tag.BOOL) && (value.equals("true") || value.equals("false"));
  }

  private static Object scalarValue(final ScalarNode scalar) {
    final String value = scalar.getValue();
    final Tag tag = scalar.getTag();
    if (tag.equals(Tag.INT))
      return Long.parseLong(value);
    if (tag.equals(Tag.FLOAT))
      return Double.parseDouble(value);
    if (tag.equals(Tag.BOOL))
      return Boolean.parseBoolean(value);
    return value;
  }

  private static Yaml yaml() {
    final LoaderOptions loader = new LoaderOptions();
    loader.setProcessComments(true);
    loader.setAllowDuplicateKeys(false);
    loader.setMaxAliasesForCollections(0);
    final DumperOptions dumper = new DumperOptions();
    dumper.setProcessComments(true);
    dumper.setDefaultFlowStyle(DumperOptions.FlowStyle.BLOCK);
    dumper.setIndent(2);
    return new Yaml(new SafeConstructor(loader), new Representer(dumper), dumper, loader);
  }
}
package me.ruasus.lrcore.common.managers;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class CoreYML {
  public static final Object SECTION = new Object();
  private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd-HH-mm-ss");

  public record Result(List<String> added, List<String> resets) {
    public boolean dirty() {
      return !added.isEmpty() || !resets.isEmpty();
    }
  }

  private static boolean compatible(final Object def, final Object cur) {
    if (def == SECTION || cur == SECTION)
      return def == cur;
    if (def instanceof Number)
      return cur instanceof Number;
    if (def instanceof Boolean)
      return cur instanceof Boolean;
    if (def instanceof String)
      return cur instanceof String;
    if (def instanceof List)
      return cur instanceof List;
    return true;
  }

  private static boolean invalidEnum(final String path, final Object cur, final Map<String, Set<String>> enums) {
    Set<String> allowed = enums.get(path);
    return allowed != null && cur instanceof String s && !allowed.contains(CoreUtils.upper(s));
  }

  private static boolean under(final String path, final Set<String> prefixes) {
    for (String prefix : prefixes)
      if (prefix.isEmpty() || path.equals(prefix) || path.startsWith(prefix + "."))
        return true;
    return false;
  }

  public static Result sync(final Map<String, Object> defaults, final Map<String, Object> user, final Set<String> dynamic, final Map<String, Set<String>> enums) {
    List<String> added = new ArrayList<>();
    List<String> resets = new ArrayList<>();
    Set<String> restored = new HashSet<>();
    for (Map.Entry<String, Object> e : defaults.entrySet()) {
      String path = e.getKey();
      Object def = e.getValue();
      Object cur = user.get(path);
      boolean skip = dynamic != null && under(path, dynamic) && !under(path, restored);
      if (def == SECTION) {
        if (cur == SECTION || (cur == null && skip))
          continue;
        user.put(path, SECTION);
        (cur == null ? added : resets).add(path);
        restored.add(path);
      } else if (cur == null) {
        if (skip)
          continue;
        user.put(path, def);
        added.add(path);
      } else if (!compatible(def, cur) || enums != null && invalidEnum(path, cur, enums)) {
        user.put(path, def);
        resets.add(path);
      }
    }
    return new Result(added, resets);
  }

  public static Path backup(final Path file, final String tag, final boolean move) throws IOException {
    Path to = file.resolveSibling(file.getFileName() + "." + tag + "-" + LocalDateTime.now().format(FMT));
    return move ? Files.move(file, to, StandardCopyOption.REPLACE_EXISTING) : Files.copy(file, to, StandardCopyOption.REPLACE_EXISTING);
  }
}
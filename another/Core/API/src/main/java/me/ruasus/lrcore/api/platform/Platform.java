package me.ruasus.lrcore.api.platform;

public interface Platform {
  Platform.Type getType();

  enum Type {
    BUKKIT(Category.BACKEND),
    BUNGEECORD(Category.PROXY),
    PAPER(Category.BACKEND),
    PURPUR(Category.BACKEND),
    VELOCITY(Category.PROXY);

    private final Category category;

    Type(Category category) {
      this.category = category;
    }

    public Category getCategory() {
      return category;
    }

    public enum Category {
      BACKEND,
      PROXY
    }
  }
}
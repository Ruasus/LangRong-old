package me.ruasus.lrcore.common.internal.global.storage;

import java.util.List;

public interface ServerRepository {
  void init();

  boolean create(String id);

  List<Row> findAll();

  boolean update(String id, String display, int maxPlayers);

  boolean delete(String id);

  record Row(String id, String display, int maxPlayers) {}
}
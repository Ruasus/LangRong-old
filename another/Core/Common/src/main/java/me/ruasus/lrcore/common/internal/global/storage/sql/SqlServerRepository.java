package me.ruasus.lrcore.common.internal.global.storage.sql;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import me.ruasus.lrcore.common.external.storage.Database;
import me.ruasus.lrcore.common.external.storage.sql.SQL;
import me.ruasus.lrcore.common.internal.global.storage.ServerRepository;

public final class SqlServerRepository implements ServerRepository {
  /**
   * {@inheritDoc}
   */
  @Override
  public void init() {
    Map<String, String> columns = new LinkedHashMap<>();
    columns.put("id", "VARCHAR(255) NOT NULL");
    columns.put("display", "TEXT");
    columns.put("max_players", "INT NOT NULL DEFAULT 0");
    SQL.table(Database.dialect(), "lr_servers", columns, Set.of("id"));
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean create(final String id) {
    return SQL.update(Database.dialect().insertIgnore("lr_servers", "id"), id) > 0;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public List<Row> findAll() {
    return SQL.query(
      "SELECT id, display, max_players FROM lr_servers",
      rs -> {
        List<Row> rows = new ArrayList<>();
        while (rs.next())
          rows.add(new Row(rs.getString("id"), rs.getString("display"), rs.getInt("max_players")));
        return rows;
      }
    );
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean update(final String id, final String display, final int maxPlayers) {
    return SQL.update("UPDATE lr_servers SET display = ?, max_players = ? WHERE id = ?", display, maxPlayers, id) > 0;
  }

  /**
   * {@inheritDoc}
   */
  @Override
  public boolean delete(final String id) {
    return SQL.update("DELETE FROM lr_servers WHERE id = ?", id) > 0;
  }
}
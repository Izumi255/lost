package com.lost.server.repository;

import com.lost.server.model.GameSaveEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.List;

@Repository
public class GameSaveRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<GameSaveEntity> rowMapper = (rs, rowNum) -> {
        GameSaveEntity s = new GameSaveEntity();
        s.setId(rs.getLong("id"));
        s.setPlayerId(rs.getLong("player_id"));
        s.setCurrentLevel(rs.getInt("current_level"));
        s.setHealth(rs.getInt("health"));
        s.setMaxHealth(rs.getInt("max_health"));
        s.setSanity(rs.getDouble("sanity"));
        s.setPositionX(rs.getDouble("position_x"));
        s.setPositionY(rs.getDouble("position_y"));
        s.setSaveName(rs.getString("save_name"));
        Timestamp savedAt = rs.getTimestamp("saved_at");
        if (savedAt != null) s.setSavedAt(savedAt.toLocalDateTime());
        return s;
    };

    public List<GameSaveEntity> findByPlayerId(Long playerId) {
        return jdbcTemplate.query("SELECT * FROM game_saves WHERE player_id = ?", rowMapper, playerId);
    }

    public GameSaveEntity save(GameSaveEntity entity) {
        if (entity.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO game_saves (player_id, current_level, health, max_health, sanity, position_x, position_y, save_name, saved_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new String[]{"ID"});
                ps.setLong(1, entity.getPlayerId());
                ps.setInt(2, entity.getCurrentLevel());
                ps.setInt(3, entity.getHealth());
                ps.setInt(4, entity.getMaxHealth());
                ps.setDouble(5, entity.getSanity());
                ps.setDouble(6, entity.getPositionX());
                ps.setDouble(7, entity.getPositionY());
                ps.setString(8, entity.getSaveName());
                ps.setTimestamp(9, Timestamp.valueOf(entity.getSavedAt()));
                return ps;
            }, keyHolder);
            entity.setId(((Number) keyHolder.getKeys().get("ID")).longValue());
        } else {
            jdbcTemplate.update(
                    "UPDATE game_saves SET player_id=?, current_level=?, health=?, max_health=?, sanity=?, position_x=?, position_y=?, save_name=?, saved_at=? WHERE id=?",
                    entity.getPlayerId(), entity.getCurrentLevel(), entity.getHealth(),
                    entity.getMaxHealth(), entity.getSanity(), entity.getPositionX(),
                    entity.getPositionY(), entity.getSaveName(),
                    Timestamp.valueOf(entity.getSavedAt()), entity.getId());
        }
        return entity;
    }

    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM game_saves WHERE id = ?", id);
    }
}


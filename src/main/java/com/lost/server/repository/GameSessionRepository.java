package com.lost.server.repository;

import com.lost.server.model.GameSessionEntity;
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
import java.util.Optional;

@Repository
public class GameSessionRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<GameSessionEntity> rowMapper = (rs, rowNum) -> {
        GameSessionEntity s = new GameSessionEntity();
        s.setId(rs.getLong("id"));
        s.setSessionCode(rs.getString("session_code"));
        s.setHostPlayerId(rs.getLong("host_player_id"));
        s.setMaxPlayers(rs.getInt("max_players"));
        s.setStatus(rs.getString("status"));
        s.setCurrentLevel(rs.getInt("current_level"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null)
            s.setCreatedAt(createdAt.toLocalDateTime());
        return s;
    };

    public Optional<GameSessionEntity> findBySessionCode(String sessionCode) {
        List<GameSessionEntity> results = jdbcTemplate.query(
                "SELECT * FROM game_sessions WHERE session_code = ?", rowMapper, sessionCode);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public GameSessionEntity save(GameSessionEntity entity) {
        if (entity.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO game_sessions (session_code, host_player_id, max_players, status, current_level, created_at) VALUES (?, ?, ?, ?, ?, ?)",
                        new String[] { "ID" });
                ps.setString(1, entity.getSessionCode());
                ps.setLong(2, entity.getHostPlayerId());
                ps.setInt(3, entity.getMaxPlayers());
                ps.setString(4, entity.getStatus());
                ps.setInt(5, entity.getCurrentLevel());
                ps.setTimestamp(6, Timestamp.valueOf(entity.getCreatedAt()));
                return ps;
            }, keyHolder);
            entity.setId(((Number) keyHolder.getKeys().get("ID")).longValue());
        }
        return entity;
    }

    public List<GameSessionEntity> findAll() {
        return jdbcTemplate.query("SELECT * FROM game_sessions", rowMapper);
    }
}

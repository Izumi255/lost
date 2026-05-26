package com.lost.server.repository;

import com.lost.server.model.SessionPlayerEntity;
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
public class SessionPlayerRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<SessionPlayerEntity> rowMapper = (rs, rowNum) -> {
        SessionPlayerEntity sp = new SessionPlayerEntity();
        sp.setId(rs.getLong("id"));
        sp.setSessionId(rs.getLong("session_id"));
        sp.setPlayerId(rs.getLong("player_id"));
        sp.setPositionX(rs.getDouble("position_x"));
        sp.setPositionY(rs.getDouble("position_y"));
        sp.setHealth(rs.getInt("health"));
        sp.setAlive(rs.getBoolean("is_alive"));
        sp.setDirection(rs.getInt("direction"));
        sp.setAnimationState(rs.getString("animation_state"));
        Timestamp joinedAt = rs.getTimestamp("joined_at");
        if (joinedAt != null) sp.setJoinedAt(joinedAt.toLocalDateTime());
        return sp;
    };

    public List<SessionPlayerEntity> findBySessionId(Long sessionId) {
        return jdbcTemplate.query("SELECT * FROM session_players WHERE session_id = ?", rowMapper, sessionId);
    }

    public Optional<SessionPlayerEntity> findBySessionIdAndPlayerId(Long sessionId, Long playerId) {
        List<SessionPlayerEntity> results = jdbcTemplate.query(
                "SELECT * FROM session_players WHERE session_id = ? AND player_id = ?",
                rowMapper, sessionId, playerId);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public SessionPlayerEntity save(SessionPlayerEntity entity) {
        if (entity.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO session_players (session_id, player_id, position_x, position_y, health, is_alive, direction, animation_state, joined_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)",
                        new String[] { "ID" });
                ps.setLong(1, entity.getSessionId());
                ps.setLong(2, entity.getPlayerId());
                ps.setDouble(3, entity.getPositionX());
                ps.setDouble(4, entity.getPositionY());
                ps.setInt(5, entity.getHealth());
                ps.setBoolean(6, entity.isAlive());
                ps.setInt(7, entity.getDirection());
                ps.setString(8, entity.getAnimationState());
                ps.setTimestamp(9, Timestamp.valueOf(entity.getJoinedAt()));
                return ps;
            }, keyHolder);
            entity.setId(((Number) keyHolder.getKeys().get("ID")).longValue());
        } else {
            jdbcTemplate.update(
                    "UPDATE session_players SET position_x = ?, position_y = ?, health = ?, is_alive = ?, direction = ?, animation_state = ? WHERE id = ?",
                    entity.getPositionX(), entity.getPositionY(), entity.getHealth(), entity.isAlive(), entity.getDirection(), entity.getAnimationState(), entity.getId());
        }
        return entity;
    }
}

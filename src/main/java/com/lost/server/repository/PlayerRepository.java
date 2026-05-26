package com.lost.server.repository;

import com.lost.server.model.PlayerEntity;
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
public class PlayerRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<PlayerEntity> rowMapper = (rs, rowNum) -> {
        PlayerEntity p = new PlayerEntity();
        p.setId(rs.getLong("id"));
        p.setUsername(rs.getString("username"));
        p.setPasswordHash(rs.getString("password_hash"));
        p.setEmail(rs.getString("email"));
        p.setRole(rs.getString("role"));
        p.setTotalScore(rs.getInt("total_score"));
        p.setMaxLevelReached(rs.getInt("max_level_reached"));
        Timestamp createdAt = rs.getTimestamp("created_at");
        if (createdAt != null) p.setCreatedAt(createdAt.toLocalDateTime());
        Timestamp lastLogin = rs.getTimestamp("last_login");
        if (lastLogin != null) p.setLastLogin(lastLogin.toLocalDateTime());
        return p;
    };

    public Optional<PlayerEntity> findByUsername(String username) {
        List<PlayerEntity> results = jdbcTemplate.query(
                "SELECT * FROM players WHERE username = ?", rowMapper, username);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public boolean existsByUsername(String username) {
        Integer count = jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM players WHERE username = ?", Integer.class, username);
        return count != null && count > 0;
    }

    public PlayerEntity save(PlayerEntity player) {
        if (player.getId() == null) {
            KeyHolder keyHolder = new GeneratedKeyHolder();
            jdbcTemplate.update(connection -> {
                PreparedStatement ps = connection.prepareStatement(
                        "INSERT INTO players (username, password_hash, email, role, total_score, max_level_reached, created_at, last_login) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
                        new String[]{"ID"});
                ps.setString(1, player.getUsername());
                ps.setString(2, player.getPasswordHash());
                ps.setString(3, player.getEmail());
                ps.setString(4, player.getRole());
                ps.setInt(5, player.getTotalScore());
                ps.setInt(6, player.getMaxLevelReached());
                ps.setTimestamp(7, Timestamp.valueOf(player.getCreatedAt()));
                ps.setTimestamp(8, player.getLastLogin() != null ? Timestamp.valueOf(player.getLastLogin()) : null);
                return ps;
            }, keyHolder);
            player.setId(((Number) keyHolder.getKeys().get("ID")).longValue());
        } else {
            jdbcTemplate.update(
                    "UPDATE players SET username=?, password_hash=?, email=?, role=?, total_score=?, max_level_reached=?, last_login=? WHERE id=?",
                    player.getUsername(), player.getPasswordHash(), player.getEmail(),
                    player.getRole(), player.getTotalScore(), player.getMaxLevelReached(),
                    player.getLastLogin() != null ? Timestamp.valueOf(player.getLastLogin()) : null,
                    player.getId());
        }
        return player;
    }

    public Optional<PlayerEntity> findById(Long id) {
        List<PlayerEntity> results = jdbcTemplate.query(
                "SELECT * FROM players WHERE id = ?", rowMapper, id);
        return results.isEmpty() ? Optional.empty() : Optional.of(results.get(0));
    }

    public void deleteById(Long id) {
        jdbcTemplate.update("DELETE FROM players WHERE id = ?", id);
    }
}


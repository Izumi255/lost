package com.lost.server.repository;

import com.lost.server.model.LeaderboardEntryEntity;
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
public class LeaderboardRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<LeaderboardEntryEntity> rowMapper = (rs, rowNum) -> {
        LeaderboardEntryEntity e = new LeaderboardEntryEntity();
        e.setId(rs.getLong("id"));
        e.setPlayerId(rs.getLong("player_id"));
        e.setScore(rs.getInt("score"));
        e.setLevelCompleted(rs.getInt("level_completed"));
        e.setCompletionTimeSec(rs.getDouble("completion_time_sec"));
        Timestamp achievedAt = rs.getTimestamp("achieved_at");
        if (achievedAt != null) e.setAchievedAt(achievedAt.toLocalDateTime());
        return e;
    };

    public List<LeaderboardEntryEntity> findTop10ByOrderByScoreDesc() {
        return jdbcTemplate.query("SELECT * FROM leaderboard_entries ORDER BY score DESC LIMIT 10", rowMapper);
    }

    public LeaderboardEntryEntity save(LeaderboardEntryEntity entry) {
        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(
                    "INSERT INTO leaderboard_entries (player_id, score, level_completed, completion_time_sec, achieved_at) VALUES (?, ?, ?, ?, ?)",
                    new String[]{"ID"});
            ps.setLong(1, entry.getPlayerId());
            ps.setInt(2, entry.getScore());
            ps.setInt(3, entry.getLevelCompleted());
            ps.setDouble(4, entry.getCompletionTimeSec());
            ps.setTimestamp(5, Timestamp.valueOf(entry.getAchievedAt()));
            return ps;
        }, keyHolder);
        entry.setId(((Number) keyHolder.getKeys().get("ID")).longValue());
        return entry;
    }
}


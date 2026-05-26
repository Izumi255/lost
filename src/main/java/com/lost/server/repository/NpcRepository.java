package com.lost.server.repository;

import com.lost.server.model.NpcEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class NpcRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<NpcEntity> rowMapper = (rs, rowNum) -> {
        NpcEntity n = new NpcEntity();
        n.setId(rs.getLong("id"));
        n.setNpcName(rs.getString("npc_name"));
        n.setPortraitPath(rs.getString("portrait_path"));
        n.setSpritePath(rs.getString("sprite_path"));
        n.setLevelNumber(rs.getInt("level_number"));
        n.setSpawnX(rs.getDouble("spawn_x"));
        n.setSpawnY(rs.getDouble("spawn_y"));
        n.setNpcType(rs.getString("npc_type"));
        return n;
    };

    public List<NpcEntity> findByLevelNumber(int levelNumber) {
        return jdbcTemplate.query("SELECT * FROM npcs WHERE level_number = ?", rowMapper, levelNumber);
    }

    public List<NpcEntity> findAll() {
        return jdbcTemplate.query("SELECT * FROM npcs", rowMapper);
    }
}


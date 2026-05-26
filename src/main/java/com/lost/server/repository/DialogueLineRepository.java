package com.lost.server.repository;

import com.lost.server.model.DialogueLineEntity;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public class DialogueLineRepository {

    @Autowired
    private JdbcTemplate jdbcTemplate;

    private final RowMapper<DialogueLineEntity> rowMapper = (rs, rowNum) -> {
        DialogueLineEntity d = new DialogueLineEntity();
        d.setId(rs.getLong("id"));
        d.setNpcId(rs.getLong("npc_id"));
        d.setLineOrder(rs.getInt("line_order"));
        d.setSpeakerName(rs.getString("speaker_name"));
        d.setPortraitKey(rs.getString("portrait_key"));
        d.setDialogueText(rs.getString("dialogue_text"));
        d.setTriggerCondition(rs.getString("trigger_condition"));
        return d;
    };

    public List<DialogueLineEntity> findByNpcIdOrderByLineOrderAsc(Long npcId) {
        return jdbcTemplate.query(
                "SELECT * FROM dialogue_lines WHERE npc_id = ? ORDER BY line_order ASC", rowMapper, npcId);
    }
}


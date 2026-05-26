package com.lost.server.controller;

import com.lost.server.model.DialogueLineEntity;
import com.lost.server.model.NpcEntity;
import com.lost.server.repository.DialogueLineRepository;
import com.lost.server.repository.NpcRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class NpcController {

    @Autowired
    private NpcRepository npcRepository;

    @Autowired
    private DialogueLineRepository dialogueLineRepository;

    @GetMapping("/npcs/level/{level}")
    public ResponseEntity<List<NpcEntity>> getNpcsByLevel(@PathVariable int level) {
        return ResponseEntity.ok(npcRepository.findByLevelNumber(level));
    }

    @GetMapping("/dialogues/{npcId}")
    public ResponseEntity<List<DialogueLineEntity>> getDialogues(@PathVariable Long npcId) {
        return ResponseEntity.ok(dialogueLineRepository.findByNpcIdOrderByLineOrderAsc(npcId));
    }
}

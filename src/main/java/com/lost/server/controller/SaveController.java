package com.lost.server.controller;

import com.lost.server.model.GameSaveEntity;
import com.lost.server.service.SaveService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/saves")
public class SaveController {

    @Autowired
    private SaveService saveService;

    @PostMapping
    public ResponseEntity<?> save(@RequestBody GameSaveEntity saveEntity) {
        GameSaveEntity saved = saveService.save(saveEntity);
        return ResponseEntity.ok(Map.of("saveId", saved.getId(), "message", "Game saved"));
    }

    @GetMapping("/{playerId}")
    public ResponseEntity<List<GameSaveEntity>> getSaves(@PathVariable Long playerId) {
        List<GameSaveEntity> saves = saveService.getByPlayerId(playerId);
        return ResponseEntity.ok(saves);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSave(@PathVariable Long id) {
        saveService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Save deleted"));
    }
}

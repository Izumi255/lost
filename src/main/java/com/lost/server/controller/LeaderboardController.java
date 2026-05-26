package com.lost.server.controller;

import com.lost.server.model.LeaderboardEntryEntity;
import com.lost.server.service.LeaderboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/leaderboard")
public class LeaderboardController {

    @Autowired
    private LeaderboardService leaderboardService;

    @GetMapping
    public ResponseEntity<List<LeaderboardEntryEntity>> getTop() {
        return ResponseEntity.ok(leaderboardService.getTop10());
    }

    @PostMapping
    public ResponseEntity<?> addEntry(@RequestBody LeaderboardEntryEntity entry) {
        LeaderboardEntryEntity saved = leaderboardService.addEntry(entry);
        return ResponseEntity.ok(Map.of("id", saved.getId(), "message", "Score added"));
    }
}

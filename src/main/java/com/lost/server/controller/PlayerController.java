package com.lost.server.controller;

import com.lost.server.model.PlayerEntity;
import com.lost.server.service.PlayerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    @Autowired
    private PlayerService playerService;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        try {
            PlayerEntity player = playerService.register(
                    body.get("username"),
                    body.get("password"),
                    body.get("email")
            );
            return ResponseEntity.ok(Map.of(
                    "id", player.getId(),
                    "username", player.getUsername(),
                    "message", "Registration successful"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            Map<String, Object> result = playerService.login(
                    body.get("username"),
                    body.get("password")
            );
            return ResponseEntity.ok(result);
        } catch (RuntimeException e) {
            return ResponseEntity.status(401).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getPlayer(@PathVariable Long id) {
        return playerService.getById(id)
                .map(player -> ResponseEntity.ok(Map.of(
                        "id", player.getId(),
                        "username", player.getUsername(),
                        "email", player.getEmail() != null ? player.getEmail() : "",
                        "role", player.getRole(),
                        "totalScore", player.getTotalScore(),
                        "maxLevelReached", player.getMaxLevelReached()
                )))
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updatePlayer(@PathVariable Long id, @RequestBody PlayerEntity updates) {
        try {
            PlayerEntity updated = playerService.update(id, updates);
            return ResponseEntity.ok(Map.of("id", updated.getId(), "message", "Updated"));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deletePlayer(@PathVariable Long id) {
        playerService.delete(id);
        return ResponseEntity.ok(Map.of("message", "Deleted"));
    }
}

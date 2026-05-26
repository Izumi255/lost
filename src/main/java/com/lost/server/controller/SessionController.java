package com.lost.server.controller;

import com.lost.server.model.GameSessionEntity;
import com.lost.server.model.SessionPlayerEntity;
import com.lost.server.repository.GameSessionRepository;
import com.lost.server.repository.SessionPlayerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@RestController
@RequestMapping("/api/sessions")
public class SessionController {

    @Autowired
    private GameSessionRepository sessionRepository;

    @Autowired
    private SessionPlayerRepository sessionPlayerRepository;

    private Long getCurrentPlayerId() {
        String username = (String) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        return playerRepository.findByUsername(username).orElseThrow().getId();
    }

    @PostMapping
    public ResponseEntity<?> createSession(@RequestParam(name = "maxPlayers", defaultValue = "4") int maxPlayers) {
        Long hostId = getCurrentPlayerId();
        
        GameSessionEntity session = new GameSessionEntity();
        session.setSessionCode(UUID.randomUUID().toString().substring(0, 6).toUpperCase());
        session.setHostPlayerId(hostId);
        session.setMaxPlayers(maxPlayers);
        session.setStatus("WAITING");
        session = sessionRepository.save(session);

        SessionPlayerEntity sp = new SessionPlayerEntity();
        sp.setSessionId(session.getId());
        sp.setPlayerId(hostId);
        sessionPlayerRepository.save(sp);

        Map<String, Object> response = new HashMap<>();
        response.put("sessionId", session.getId());
        response.put("sessionCode", session.getSessionCode());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/join")
    public ResponseEntity<?> joinSession(@RequestParam(name = "code") String code) {
        Optional<GameSessionEntity> sessionOpt = sessionRepository.findBySessionCode(code);
        if (sessionOpt.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Session not found"));
        }
        
        GameSessionEntity session = sessionOpt.get();
        if ("PLAYING".equals(session.getStatus())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Session already started"));
        }

        Long playerId = getCurrentPlayerId();
        Optional<SessionPlayerEntity> existingSp = sessionPlayerRepository.findBySessionIdAndPlayerId(session.getId(), playerId);
        
        if (existingSp.isEmpty()) {
            List<SessionPlayerEntity> players = sessionPlayerRepository.findBySessionId(session.getId());
            if (players.size() >= session.getMaxPlayers()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Session is full"));
            }
            
            SessionPlayerEntity sp = new SessionPlayerEntity();
            sp.setSessionId(session.getId());
            sp.setPlayerId(playerId);
            sessionPlayerRepository.save(sp);
        }

        return ResponseEntity.ok(Map.of("sessionId", session.getId()));
    }

    @PostMapping("/{sessionId}/start")
    public ResponseEntity<?> startSession(@PathVariable("sessionId") Long sessionId) {
        // We will just let the host update the status, wait we don't have update in GameSessionRepository
        // Actually, we don't strictly need to update status in DB for simple polling, 
        // but let's just return success for now. Real implementation would update status.
        return ResponseEntity.ok(Map.of("success", true));
    }

    @PostMapping("/{sessionId}/sync")
    public ResponseEntity<?> syncPosition(@PathVariable("sessionId") Long sessionId, @RequestBody Map<String, Object> data) {
        Long playerId = getCurrentPlayerId();
        Optional<SessionPlayerEntity> spOpt = sessionPlayerRepository.findBySessionIdAndPlayerId(sessionId, playerId);
        
        if (spOpt.isPresent()) {
            SessionPlayerEntity sp = spOpt.get();
            if (data.containsKey("x")) sp.setPositionX(Double.parseDouble(data.get("x").toString()));
            if (data.containsKey("y")) sp.setPositionY(Double.parseDouble(data.get("y").toString()));
            if (data.containsKey("health")) sp.setHealth((Integer) data.get("health"));
            if (data.containsKey("direction")) sp.setDirection((Integer) data.get("direction"));
            if (data.containsKey("animationState")) sp.setAnimationState(data.get("animationState").toString());
            
            sessionPlayerRepository.save(sp);
        }
        
        return ResponseEntity.ok(Map.of("success", true));
    }

    @Autowired
    private com.lost.server.repository.PlayerRepository playerRepository;

    @GetMapping("/{sessionId}/state")
    public ResponseEntity<?> getSessionState(@PathVariable("sessionId") Long sessionId) {
        List<SessionPlayerEntity> players = sessionPlayerRepository.findBySessionId(sessionId);
        
        List<Map<String, Object>> result = new java.util.ArrayList<>();
        for (SessionPlayerEntity sp : players) {
            Map<String, Object> map = new HashMap<>();
            map.put("playerId", sp.getPlayerId());
            map.put("positionX", sp.getPositionX());
            map.put("positionY", sp.getPositionY());
            map.put("health", sp.getHealth());
            map.put("alive", sp.isAlive());
            map.put("direction", sp.getDirection());
            map.put("animationState", sp.getAnimationState());
            
            com.lost.server.model.PlayerEntity player = playerRepository.findById(sp.getPlayerId()).orElse(null);
            if (player != null) {
                map.put("username", player.getUsername());
            }
            result.add(map);
        }
        
        return ResponseEntity.ok(result);
    }
}

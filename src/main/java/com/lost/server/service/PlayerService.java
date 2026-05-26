package com.lost.server.service;

import com.lost.server.config.JwtUtil;
import com.lost.server.model.PlayerEntity;
import com.lost.server.repository.PlayerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
public class PlayerService {

    @Autowired
    private PlayerRepository playerRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JwtUtil jwtUtil;

    public PlayerEntity register(String username, String password, String email) {
        if (playerRepository.existsByUsername(username)) {
            throw new RuntimeException("Username already exists");
        }
        PlayerEntity player = new PlayerEntity(username, passwordEncoder.encode(password), email);
        return playerRepository.save(player);
    }

    public Map<String, Object> login(String username, String password) {
        Optional<PlayerEntity> opt = playerRepository.findByUsername(username);
        if (opt.isEmpty()) {
            throw new RuntimeException("User not found");
        }
        PlayerEntity player = opt.get();
        if (!passwordEncoder.matches(password, player.getPasswordHash())) {
            throw new RuntimeException("Invalid password");
        }
        player.setLastLogin(LocalDateTime.now());
        playerRepository.save(player);

        String token = jwtUtil.generateToken(player.getUsername(), player.getRole());

        Map<String, Object> result = new HashMap<>();
        result.put("token", token);
        result.put("playerId", player.getId());
        result.put("username", player.getUsername());
        result.put("role", player.getRole());
        return result;
    }

    public Optional<PlayerEntity> getById(Long id) {
        return playerRepository.findById(id);
    }

    public PlayerEntity update(Long id, PlayerEntity updates) {
        PlayerEntity player = playerRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Player not found"));
        if (updates.getEmail() != null) player.setEmail(updates.getEmail());
        if (updates.getTotalScore() > 0) player.setTotalScore(updates.getTotalScore());
        if (updates.getMaxLevelReached() > 0) player.setMaxLevelReached(updates.getMaxLevelReached());
        return playerRepository.save(player);
    }

    public void delete(Long id) {
        playerRepository.deleteById(id);
    }
}

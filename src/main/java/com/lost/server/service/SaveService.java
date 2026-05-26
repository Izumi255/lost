package com.lost.server.service;

import com.lost.server.model.GameSaveEntity;
import com.lost.server.repository.GameSaveRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SaveService {

    @Autowired
    private GameSaveRepository gameSaveRepository;

    public GameSaveEntity save(GameSaveEntity saveEntity) {
        saveEntity.setSavedAt(LocalDateTime.now());
        return gameSaveRepository.save(saveEntity);
    }

    public List<GameSaveEntity> getByPlayerId(Long playerId) {
        return gameSaveRepository.findByPlayerId(playerId);
    }

    public void delete(Long id) {
        gameSaveRepository.deleteById(id);
    }
}

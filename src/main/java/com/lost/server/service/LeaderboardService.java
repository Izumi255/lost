package com.lost.server.service;

import com.lost.server.model.LeaderboardEntryEntity;
import com.lost.server.repository.LeaderboardRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class LeaderboardService {

    @Autowired
    private LeaderboardRepository leaderboardRepository;

    public LeaderboardEntryEntity addEntry(LeaderboardEntryEntity entry) {
        entry.setAchievedAt(LocalDateTime.now());
        return leaderboardRepository.save(entry);
    }

    public List<LeaderboardEntryEntity> getTop10() {
        return leaderboardRepository.findTop10ByOrderByScoreDesc();
    }
}

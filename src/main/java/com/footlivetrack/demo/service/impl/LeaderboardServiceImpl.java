// service/impl/LeaderboardServiceImpl.java
package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.LeaderboardEntry;
import com.footlivetrack.demo.dto.LeaderboardEntryDTO;
import com.footlivetrack.demo.repository.interfaces.LeaderboardPersistenceRepository;
import com.footlivetrack.demo.service.interfaces.LeaderboardService;
import com.footlivetrack.demo.service.mapper.LeaderboardMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LeaderboardServiceImpl implements LeaderboardService {
    private static final String LEADERBOARD_TOPIC = "/topic/leaderboard";
    private static final int DEFAULT_LEADERBOARD_LIMIT = 10;

    private final LeaderboardPersistenceRepository leaderboardRepository;
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional(readOnly = true)
    public List<LeaderboardEntryDTO> getTopWinners(int limit) {
        List<LeaderboardEntry> entries = leaderboardRepository.findTopWinners(limit);
        return entries.stream()
                .map(LeaderboardMapper::toDto)
                .collect(Collectors.toList());
    }

    @Scheduled(fixedRate = 5000) // Update every 5 seconds
    @Transactional(readOnly = true)
    public void broadcastLeaderboard() {
        List<LeaderboardEntryDTO> leaderboard = getTopWinners(DEFAULT_LEADERBOARD_LIMIT);
        messagingTemplate.convertAndSend(LEADERBOARD_TOPIC, leaderboard);
    }
}
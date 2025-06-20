package com.footlivetrack.demo.repository.impl;

import com.footlivetrack.demo.domain.LeaderboardEntry;
import com.footlivetrack.demo.entity.LeaderboardEntryEntity;
import com.footlivetrack.demo.repository.interfaces.LeaderboardPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.LeaderboardRepository;
import com.footlivetrack.demo.repository.mapper.LeaderboardEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class LeaderboardPersistenceRepositoryImpl implements LeaderboardPersistenceRepository {

    private final LeaderboardRepository leaderboardRepository;

    @Override
    public List<LeaderboardEntry> findTopWinners(int limit) {
        List<LeaderboardEntryEntity> entities = leaderboardRepository
                .findAllByOrderByTotalWinningsDesc(PageRequest.of(0, limit));
        return entities.stream()
                .map(LeaderboardEntityMapper::toDomain)
                .collect(Collectors.toList());
    }
}
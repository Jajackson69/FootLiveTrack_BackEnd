package com.footlivetrack.demo.repository.interfaces;

import com.footlivetrack.demo.domain.LeaderboardEntry;

import java.util.List;

public interface LeaderboardPersistenceRepository {
    List<LeaderboardEntry> findTopWinners(int limit);
}
// repository/mapper/LeaderboardEntityMapper.java
package com.footlivetrack.demo.repository.mapper;

import com.footlivetrack.demo.domain.LeaderboardEntry;
import com.footlivetrack.demo.entity.LeaderboardEntryEntity;
import org.springframework.stereotype.Component;

@Component
public class LeaderboardEntityMapper {

    private LeaderboardEntityMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static LeaderboardEntry toDomain(LeaderboardEntryEntity entity) {
        if (entity == null) {
            return null;
        }
        return LeaderboardEntry.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .totalWinnings(entity.getTotalWinnings())
                .build();

    }

    public static LeaderboardEntryEntity toEntity(LeaderboardEntry domain) {
        if (domain == null) {
            return null;
        }
        LeaderboardEntryEntity entity = new LeaderboardEntryEntity();
        entity.setUsername(domain.getUsername());
        entity.setTotalWinnings(domain.getTotalWinnings());
        return entity;
    }
}
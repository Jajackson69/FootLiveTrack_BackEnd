package com.footlivetrack.demo.service.mapper;

import com.footlivetrack.demo.domain.LeaderboardEntry;
import com.footlivetrack.demo.dto.LeaderboardEntryDTO;
import com.footlivetrack.demo.entity.LeaderboardEntryEntity;

public class LeaderboardMapper {

    private LeaderboardMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static LeaderboardEntryDTO toDto(LeaderboardEntry domain) {
        if (domain == null) {
            return null;
        }
        LeaderboardEntryDTO dto = new LeaderboardEntryDTO();
        dto.setUsername(domain.getUsername());
        dto.setTotalWinnings(domain.getTotalWinnings());
        return dto;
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
        entity.setId(domain.getId());
        entity.setUsername(domain.getUsername());
        entity.setTotalWinnings(domain.getTotalWinnings());
        return entity;
    }

    public static LeaderboardEntry toDomain(LeaderboardEntryDTO dto) {
        if (dto == null) {
            return null;
        }
        return LeaderboardEntry.builder()
                .username(dto.getUsername())
                .totalWinnings(dto.getTotalWinnings())
                .build();
    }

    public static LeaderboardEntryDTO toResponseDTO(LeaderboardEntry domain) {
        return toDto(domain);
    }
}
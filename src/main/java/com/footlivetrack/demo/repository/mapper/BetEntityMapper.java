package com.footlivetrack.demo.repository.mapper;

import com.footlivetrack.demo.domain.Bet;
import com.footlivetrack.demo.domain.BetType;
import com.footlivetrack.demo.domain.BetStatus;
import com.footlivetrack.demo.entity.BetEntity;
import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.entity.BetTypeEntity;
import com.footlivetrack.demo.entity.BetStatusEntity;

public class BetEntityMapper {

    private BetEntityMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static Bet toDomain(BetEntity entity) {
        if (entity == null) return null;

        return Bet.builder()
                .id(entity.getId())
                .userId(entity.getUser() != null ? entity.getUser().getId() : null)
                .matchId(entity.getMatch() != null ? entity.getMatch().getId() : null)
                .amount(entity.getAmount())
                .betType(toDomainBetType(entity.getBetType()))
                .potentialWinnings(entity.getPotentialWinnings() != null ? entity.getPotentialWinnings() : 0.0)
                .odds(entity.getOdds() != null ? entity.getOdds() : 0.0)
                .status(toDomainBetStatus(entity.getStatus()))
                .placedAt(entity.getPlacedAt())
                .settledAt(entity.getSettledAt())
                .totalGoalsValue(entity.getTotalGoalsValue())
                .overUnderSelection(entity.getOverUnderSelection())
                .team(entity.getTeam())
                .build();
    }

    public static BetEntity toEntity(Bet domain, UserEntity user, MatchEntity match) {
        if (domain == null) return null;

        return BetEntity.builder()
                .id(domain.getId())
                .user(user)
                .match(match)
                .amount(domain.getAmount())
                .betType(toEntityBetType(domain.getBetType()))
                .potentialWinnings(domain.getPotentialWinnings())
                .odds(domain.getOdds())
                .status(toEntityBetStatus(domain.getStatus()))
                .placedAt(domain.getPlacedAt())
                .settledAt(domain.getSettledAt())
                .totalGoalsValue(domain.getTotalGoalsValue())
                .overUnderSelection(domain.getOverUnderSelection())
                .team(domain.getTeam())
                .build();
    }

    private static BetType toDomainBetType(BetTypeEntity betTypeEntity) {
        return betTypeEntity == null ? null : BetType.valueOf(betTypeEntity.name());
    }

    private static BetTypeEntity toEntityBetType(BetType betType) {
        return betType == null ? null : BetTypeEntity.valueOf(betType.name());
    }

    private static BetStatus toDomainBetStatus(BetStatusEntity statusEntity) {
        return statusEntity == null ? null : BetStatus.valueOf(statusEntity.name());
    }

    private static BetStatusEntity toEntityBetStatus(BetStatus status) {
        return status == null ? null : BetStatusEntity.valueOf(status.name());
    }
}

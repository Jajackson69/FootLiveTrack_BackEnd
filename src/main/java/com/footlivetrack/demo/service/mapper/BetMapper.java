package com.footlivetrack.demo.service.mapper;

import com.footlivetrack.demo.domain.Bet;
import com.footlivetrack.demo.dto.BetResponse;
import com.footlivetrack.demo.dto.PlaceBetRequest;
import com.footlivetrack.demo.dto.BetTypeDTO;
import com.footlivetrack.demo.dto.BetStatusDTO;
import com.footlivetrack.demo.domain.BetType;
import com.footlivetrack.demo.domain.BetStatus;

import java.time.LocalDateTime;

public class BetMapper {

    private BetMapper() {
        throw new IllegalStateException("Utility class");
    }

    public static BetResponse toResponse(Bet bet, String matchName) {
        if (bet == null) {
            return null;
        }

        return BetResponse.builder()
                .id(bet.getId())
                .matchId(bet.getMatchId())
                .matchName(matchName)
                .amount(bet.getAmount())
                .potentialWinnings(bet.getPotentialWinnings())
                .odds(bet.getOdds())
                .betType(toDtoBetType(bet.getBetType()))
                .status(toDtoStatus(bet.getStatus()))
                .placedAt(bet.getPlacedAt())
                .totalGoalsValue(bet.getTotalGoalsValue())
                .overUnderSelection(bet.getOverUnderSelection())
                .team(bet.getTeam())
                .build();
    }

    public static Bet toDomain(Long userId, PlaceBetRequest request, double odds, double potentialWinnings) {
        if (request == null || userId == null) {
            return null;
        }

        return Bet.builder()
                .userId(userId)
                .matchId(request.getMatchId())
                .amount(request.getAmount())
                .betType(toDomainBetType(request.getBetType()))
                .odds(odds)
                .potentialWinnings(potentialWinnings)
                .status(BetStatus.PENDING)
                .placedAt(LocalDateTime.now())
                .totalGoalsValue(request.getTotalGoalsValue())
                .overUnderSelection(request.getOverUnderSelection())
                .team(request.getTeam())
                .build();
    }

    // --- ENUM MAPPING ---
    public static BetType toDomainBetType(BetTypeDTO dtoType) {
        return dtoType == null ? null : BetType.valueOf(dtoType.name());
    }

    public static BetTypeDTO toDtoBetType(BetType domainType) {
        return domainType == null ? null : BetTypeDTO.valueOf(domainType.name());
    }

    public static BetStatus toDomainStatus(BetStatusDTO dtoStatus) {
        return dtoStatus == null ? null : BetStatus.valueOf(dtoStatus.name());
    }

    public static BetStatusDTO toDtoStatus(BetStatus domainStatus) {
        return domainStatus == null ? null : BetStatusDTO.valueOf(domainStatus.name());
    }
}

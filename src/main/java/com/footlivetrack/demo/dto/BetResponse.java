package com.footlivetrack.demo.dto;

import com.footlivetrack.demo.entity.Bet.BetStatus;
import com.footlivetrack.demo.entity.Bet.BetType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BetResponse {
    private Long id;
    private Long matchId;
    private String matchName;
    private Double amount;
    private Double potentialWinnings;
    private Double odds;
    private BetType betType;
    private BetStatus status;
    private LocalDateTime placedAt;
}

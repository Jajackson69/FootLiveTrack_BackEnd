package com.footlivetrack.demo.dto;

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
    private BetTypeDTO betType;
    private BetStatusDTO status;
    private LocalDateTime placedAt;
    private Double totalGoalsValue;
    private String overUnderSelection;
    private String team; // 'HOME' or 'AWAY' for TOTAL_GOALS_TEAM
    private String userEmail; // for admin display
}

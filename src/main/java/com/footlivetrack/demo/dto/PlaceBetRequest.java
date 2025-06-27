package com.footlivetrack.demo.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.DecimalMin;
import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class PlaceBetRequest {
    @NotNull(message = "Match ID is required")
    private Long matchId;
    
    @NotNull(message = "Bet type is required")
    private BetTypeDTO betType;
    
    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", inclusive = true, message = "Amount must be at least 0.01")
    private Double amount;

    private Double totalGoalsValue; // For TOTAL_GOALS bet type
    private String overUnderSelection; // 'OVER' or 'UNDER' for TOTAL_GOALS
    private String team; // 'HOME' or 'AWAY' for TOTAL_GOALS_TEAM
}

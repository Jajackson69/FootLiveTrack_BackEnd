package com.footlivetrack.demo.dto;

import com.footlivetrack.demo.entity.Bet.BetType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Data;

@Data
public class PlaceBetRequest {
    @NotNull(message = "Match ID is required")
    private Long matchId;
    
    @NotNull(message = "Bet type is required")
    private BetType betType;
    
    @NotNull(message = "Amount is required")
    @Positive(message = "Amount must be positive")
    private Double amount;
}

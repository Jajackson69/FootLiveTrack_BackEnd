package com.footlivetrack.demo.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "bets")
public class Bet {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "match_id", nullable = false)
    private MatchEntity match;
    
    @Column(nullable = false)
    private Double amount;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BetType betType;
    
    @Column(nullable = false)
    private Double potentialWinnings;
    
    @Column(nullable = false)
    private Double odds;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BetStatus status;
    
    @Column(nullable = false)
    private LocalDateTime placedAt;
    
    private LocalDateTime settledAt;
    
    public enum BetStatus {
        PENDING,
        WON,
        LOST,
        CANCELLED
    }
    
    public enum BetType {
        HOME_WIN,
        DRAW,
        AWAY_WIN,
        // Ajoutez d'autres types de paris si nécessaire
    }
}

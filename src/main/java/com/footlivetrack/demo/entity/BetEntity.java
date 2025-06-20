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
public class BetEntity {
    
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
    private BetTypeEntity betType;
    
    @Column(nullable = false)
    private Double potentialWinnings;
    
    @Column(nullable = false)
    private Double odds;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BetStatusEntity status;
    
    @Column(nullable = false)
    private LocalDateTime placedAt;
    
    private LocalDateTime settledAt;
    
    @Column(nullable = true)
    private Double totalGoalsValue;
    
    @Column(nullable = true)
    private String overUnderSelection;
    
    @Column(nullable = true)
    private String team;

}

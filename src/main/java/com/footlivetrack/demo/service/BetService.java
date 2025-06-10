package com.footlivetrack.demo.service;

import com.footlivetrack.demo.dto.BetResponse;
import com.footlivetrack.demo.dto.PlaceBetRequest;
import com.footlivetrack.demo.entity.Bet;
import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.exception.InsufficientBalanceException;
import com.footlivetrack.demo.exception.ResourceNotFoundException;
import com.footlivetrack.demo.repository.interfaces.BetRepository;
import com.footlivetrack.demo.repository.interfaces.MatchRepository;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class BetService {

    private final BetRepository betRepository;
    private final UserRepository userRepository;
    private final MatchRepository matchRepository;

    @Transactional
    public BetResponse placeBet(Long userId, PlaceBetRequest request) {
        UserEntity user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        MatchEntity match = matchRepository.findById(request.getMatchId())
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + request.getMatchId()));

        if (user.getBalance() < request.getAmount()) {
            throw new InsufficientBalanceException("Insufficient balance to place this bet");
        }

        // Vérifier si le solde est suffisant pour le nouveau pari
        if (user.getBalance() < request.getAmount()) {
            throw new InsufficientBalanceException("Insufficient balance to place this bet");
        }
        
        // Récupérer la cote en fonction du type de pari
        double odds;
        switch (request.getBetType()) {
            case HOME_WIN:
                odds = match.getOddsHome();
                break;
            case AWAY_WIN:
                odds = match.getOddsAway();
                break;
            case DRAW:
                odds = match.getOddsDraw();
                break;
            default:
                throw new IllegalArgumentException("Invalid bet type");
        }

        double potentialWinnings = calculatePotentialWinnings(request.getAmount(), odds);

        Bet bet = Bet.builder()
                .user(user)
                .match(match)
                .amount(request.getAmount())
                .betType(request.getBetType())
                .odds(odds)
                .potentialWinnings(potentialWinnings)
                .status(Bet.BetStatus.PENDING)
                .placedAt(LocalDateTime.now())
                .build();

        user.setBalance(user.getBalance() - request.getAmount());
        userRepository.save(user);
        
        Bet savedBet = betRepository.save(bet);
        
        return mapToBetResponse(savedBet);
    }

    private double calculatePotentialWinnings(double amount, double odds) {
        return amount * odds;
    }

    private BetResponse mapToBetResponse(Bet bet) {
        return BetResponse.builder()
                .id(bet.getId())
                .matchId(bet.getMatch().getId())
                .matchName(bet.getMatch().getHomeTeam() + " vs " + bet.getMatch().getAwayTeam())
                .amount(bet.getAmount())
                .potentialWinnings(bet.getPotentialWinnings())
                .odds(bet.getOdds())
                .betType(bet.getBetType())
                .status(bet.getStatus())
                .placedAt(bet.getPlacedAt())
                .build();
    }
}

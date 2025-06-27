package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.Bet;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.BetResponse;
import com.footlivetrack.demo.dto.PlaceBetRequest;
import com.footlivetrack.demo.dto.BetTypeDTO;
import com.footlivetrack.demo.dto.BetStatusDTO;
import com.footlivetrack.demo.exception.InsufficientBalanceException;
import com.footlivetrack.demo.exception.ResourceNotFoundException;
import com.footlivetrack.demo.repository.interfaces.BetPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.MatchRepository;
import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.service.interfaces.BetService;
import com.footlivetrack.demo.service.mapper.BetMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.time.LocalDateTime;
import com.footlivetrack.demo.domain.BetType;
import com.footlivetrack.demo.domain.BetStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
@RequiredArgsConstructor
public class BetServiceImpl implements BetService {

    private static final Logger logger = LoggerFactory.getLogger(BetServiceImpl.class);
    private static final String OVER = "OVER";
    private static final String UNDER = "UNDER";
    private static final String HOME = "HOME";
    private static final String AWAY = "AWAY";
    
    private final BetPersistenceRepository betPersistenceRepository;
    private final UserPersistenceRepository userPersistenceRepository;
    private final MatchRepository matchRepository; // Only for odds and match name
    private final SimpMessagingTemplate messagingTemplate;

    @Override
    @Transactional
    public BetResponse placeBet(Long userId, PlaceBetRequest request) {
        User user = userPersistenceRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        MatchEntity match = matchRepository.findById(request.getMatchId())
                .orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + request.getMatchId()));

        if (user.getBalance() < request.getAmount()) {
            throw new InsufficientBalanceException("Insufficient balance to place this bet");
        }

        // Validate required fields for TOTAL_GOALS
        if (request.getBetType() == BetTypeDTO.TOTAL_GOALS) {
            if (request.getTotalGoalsValue() == null || request.getOverUnderSelection() == null) {
                throw new IllegalArgumentException("totalGoalsValue and overUnderSelection are required for TOTAL_GOALS bets");
            }
            if (!request.getOverUnderSelection().equalsIgnoreCase(OVER) && !request.getOverUnderSelection().equalsIgnoreCase(UNDER)) {
                throw new IllegalArgumentException("overUnderSelection must be 'OVER' or 'UNDER'");
            }
        }
        // Validate required fields for TOTAL_GOALS_TEAM
        if (request.getBetType() == BetTypeDTO.TOTAL_GOALS_TEAM) {
            if (request.getTotalGoalsValue() == null || request.getOverUnderSelection() == null || request.getTeam() == null) {
                throw new IllegalArgumentException("totalGoalsValue, overUnderSelection, and team are required for TOTAL_GOALS_TEAM bets");
            }
            if (!request.getOverUnderSelection().equalsIgnoreCase("OVER") && !request.getOverUnderSelection().equalsIgnoreCase("UNDER")) {
                throw new IllegalArgumentException("overUnderSelection must be 'OVER' or 'UNDER'");
            }
            if (!request.getTeam().equalsIgnoreCase(HOME) && !request.getTeam().equalsIgnoreCase(AWAY)) {
                throw new IllegalArgumentException("team must be 'HOME' or 'AWAY'");
            }
        }

        double odds = getOddsForBetType(request.getBetType(), match);
        double potentialWinnings = calculatePotentialWinnings(request.getAmount(), odds);

        Bet bet = BetMapper.toDomain(userId, request, odds, potentialWinnings);
        Bet savedBet = betPersistenceRepository.save(bet);

        // Update user balance
        User updatedUser = user.toBuilder().balance(user.getBalance() - request.getAmount()).build();
        userPersistenceRepository.save(updatedUser);

        String matchName = match.getHomeTeam() + " vs " + match.getAwayTeam();
        return BetMapper.toResponse(savedBet, matchName);
    }

    private double getOddsForBetType(BetTypeDTO betType, MatchEntity match) {
        return switch (betType) {
            case HOME_WIN -> match.getOddsHome();
            case AWAY_WIN -> match.getOddsAway();
            case DRAW -> match.getOddsDraw();
            case TOTAL_GOALS -> 1.9; // Placeholder odds for TOTAL_GOALS, can be dynamic
            case TOTAL_GOALS_TEAM -> 2.0; // Placeholder odds for TOTAL_GOALS_TEAM, can be dynamic
        };
    }

    private double calculatePotentialWinnings(double amount, double odds) {
        return amount * odds;
    }

    @Override
    public BetResponse getBetById(Long betId, Long userId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public java.util.List<BetResponse> getUserBets(Long userId) {
        // Fetch all bets for the user
        java.util.List<Bet> bets = betPersistenceRepository.findByUserId(userId);

        // For each bet, fetch the match name (if needed)
        return bets.stream()
            .map(bet -> {
                String matchName = "";
                if (bet.getMatchId() != null) {
                    var matchOpt = matchRepository.findById(bet.getMatchId());
                    if (matchOpt.isPresent()) {
                        var match = matchOpt.get();
                        matchName = match.getHomeTeam() + " vs " + match.getAwayTeam();
                    }
                }
                return BetMapper.toResponse(bet, matchName);
            })
            .toList();
    }

    @Override
    public java.util.List<BetResponse> getMatchBets(Long matchId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void cancelBet(Long betId, Long userId) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public void settleBet(Long betId, Double winnings) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public java.util.List<BetResponse> getPendingBets() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Transactional
    public void settleBetsForMatch(Long matchId) {
        MatchEntity match = matchRepository.findById(matchId)
            .orElseThrow(() -> new ResourceNotFoundException("Match not found with id: " + matchId));
        int homeScore = match.getHomeScore();
        int awayScore = match.getAwayScore();
        // Only settle if match is not live and at least 90 minutes have passed
        if (match.isLive() || match.getCurrentMinute() < 90) {
            logger.debug("Match {} is still live or not yet at 90 minutes. Skipping settlement.", matchId);
            return;
        }
        var bets = betPersistenceRepository.findByMatchId(matchId);
        logger.info("Settling {} bets for match {} (status: {}, live: {}, minute: {})", bets.size(), matchId, match.getStatus(), match.isLive(), match.getCurrentMinute());
        for (Bet bet : bets) {
            boolean won = false;
            switch (bet.getBetType()) {
                case HOME_WIN -> won = homeScore > awayScore;
                case AWAY_WIN -> won = awayScore > homeScore;
                case DRAW -> won = homeScore == awayScore;
                case TOTAL_GOALS -> {
                    double total = (double)homeScore + awayScore;
                    if (OVER.equalsIgnoreCase(bet.getOverUnderSelection())) {
                        won = total > bet.getTotalGoalsValue();
                    } else if (UNDER.equalsIgnoreCase(bet.getOverUnderSelection())) {
                        won = total < bet.getTotalGoalsValue();
                    }
                }
                case TOTAL_GOALS_TEAM -> {
                    int teamScore = HOME.equalsIgnoreCase(bet.getTeam()) ? homeScore : awayScore;
                    if (OVER.equalsIgnoreCase(bet.getOverUnderSelection())) {
                        won = teamScore > bet.getTotalGoalsValue();
                    } else if (UNDER.equalsIgnoreCase(bet.getOverUnderSelection())) {
                        won = teamScore < bet.getTotalGoalsValue();
                    }
                }
            }
            BetStatus newStatus = won ? BetStatus.WON : BetStatus.LOST;
            Bet updatedBet = bet.toBuilder()
                .status(newStatus)
                .settledAt(LocalDateTime.now())
                .build();
            betPersistenceRepository.save(updatedBet);
            if (won) {
                User user = userPersistenceRepository.findById(bet.getUserId())
                    .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + bet.getUserId()));
                user = user.toBuilder().balance(user.getBalance() + bet.getPotentialWinnings()).build();
                userPersistenceRepository.save(user);
            }
        }
        // WebSocket notification
        messagingTemplate.convertAndSend("/topic/bets/settled", "Bets settled for match " + matchId);
    }

    @Override
    public java.util.List<BetResponse> getAllBets() {
        java.util.List<Bet> bets = betPersistenceRepository.findAll();
        return bets.stream().map(bet -> {
            String matchName = "";
            if (bet.getMatchId() != null) {
                var matchOpt = matchRepository.findById(bet.getMatchId());
                if (matchOpt.isPresent()) {
                    var match = matchOpt.get();
                    matchName = match.getHomeTeam() + " vs " + match.getAwayTeam();
                }
            }
            String userEmail = "";
            if (bet.getUserId() != null) {
                var userOpt = userPersistenceRepository.findById(bet.getUserId());
                if (userOpt.isPresent()) {
                    userEmail = userOpt.get().getEmail();
                }
            }
            BetResponse res = BetMapper.toResponse(bet, matchName);
            res.setUserEmail(userEmail);
            return res;
        }).toList();
    }

    // ... Implement other BetService methods using the same pattern ...
}

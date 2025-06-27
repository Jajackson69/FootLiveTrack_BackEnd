package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.Bet;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.BetResponse;
import com.footlivetrack.demo.dto.PlaceBetRequest;
import com.footlivetrack.demo.dto.BetTypeDTO;
import com.footlivetrack.demo.exception.InsufficientBalanceException;
import com.footlivetrack.demo.exception.ResourceNotFoundException;
import com.footlivetrack.demo.repository.interfaces.BetPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.MatchRepository;
import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.service.interfaces.BetService;
import com.footlivetrack.demo.service.mapper.BetMapper;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import com.footlivetrack.demo.domain.BetStatus;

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

        validateBetPlacement(user, request);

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

    private void validateBetPlacement(User user, PlaceBetRequest request) {
        if (user.getBalance() < request.getAmount()) {
            throw new InsufficientBalanceException("Insufficient balance to place this bet");
        }

        if (request.getBetType() == BetTypeDTO.TOTAL_GOALS) {
            validateTotalGoalsBet(request);
        } else if (request.getBetType() == BetTypeDTO.TOTAL_GOALS_TEAM) {
            validateTotalGoalsTeamBet(request);
        }
    }

    private void validateTotalGoalsBet(PlaceBetRequest request) {
        if (request.getTotalGoalsValue() == null || request.getOverUnderSelection() == null) {
            throw new IllegalArgumentException("totalGoalsValue and overUnderSelection are required for TOTAL_GOALS bets");
        }
        validateOverUnderSelection(request.getOverUnderSelection());
    }

    private void validateTotalGoalsTeamBet(PlaceBetRequest request) {
        if (request.getTotalGoalsValue() == null || request.getOverUnderSelection() == null || request.getTeam() == null) {
            throw new IllegalArgumentException("totalGoalsValue, overUnderSelection, and team are required for TOTAL_GOALS_TEAM bets");
        }
        validateOverUnderSelection(request.getOverUnderSelection());
        validateTeamSelection(request.getTeam());
    }

    private void validateOverUnderSelection(String selection) {
        if (!selection.equalsIgnoreCase(OVER) && !selection.equalsIgnoreCase(UNDER)) {
            throw new IllegalArgumentException("overUnderSelection must be 'OVER' or 'UNDER'");
        }
    }

    private void validateTeamSelection(String team) {
        if (!team.equalsIgnoreCase(HOME) && !team.equalsIgnoreCase(AWAY)) {
            throw new IllegalArgumentException("team must be 'HOME' or 'AWAY'");
        }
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
            
        if (shouldSkipSettlement(match)) {
            return;
        }

        var bets = betPersistenceRepository.findByMatchId(matchId);
        logSettlementInfo(matchId, match, bets.size());
        
        int homeScore = match.getHomeScore();
        int awayScore = match.getAwayScore();
        
        for (Bet bet : bets) {
            processBetSettlement(bet, homeScore, awayScore);
        }
        
        // WebSocket notification after all bets are processed
        messagingTemplate.convertAndSend("/topic/bets/settled", "Bets settled for match " + matchId);
    }

    private boolean shouldSkipSettlement(MatchEntity match) {
        boolean shouldSkip = match.isLive() || match.getCurrentMinute() < 90;
        if (shouldSkip) {
            logger.debug("Match {} is still live or not yet at 90 minutes. Skipping settlement.", match.getId());
        }
        return shouldSkip;
    }

    private void logSettlementInfo(Long matchId, MatchEntity match, int betCount) {
        logger.info("Settling {} bets for match {} (status: {}, live: {}, minute: {})", 
            betCount, matchId, match.getStatus(), match.isLive(), match.getCurrentMinute());
    }

    private void processBetSettlement(Bet bet, int homeScore, int awayScore) {
        boolean won = isBetWon(bet, homeScore, awayScore);
        updateBetStatus(bet, won);
        if (won) {
            distributeWinnings(bet);
        }
    }

    private boolean isBetWon(Bet bet, int homeScore, int awayScore) {
        return switch (bet.getBetType()) {
            case HOME_WIN -> homeScore > awayScore;
            case AWAY_WIN -> awayScore > homeScore;
            case DRAW -> homeScore == awayScore;
            case TOTAL_GOALS -> isTotalGoalsBetWon(bet, homeScore, awayScore);
            case TOTAL_GOALS_TEAM -> isTotalGoalsTeamBetWon(bet, homeScore, awayScore);
        };
    }

    private boolean isTotalGoalsBetWon(Bet bet, int homeScore, int awayScore) {
        double total = (double) homeScore + awayScore;
        return isOverUnderBetWon(bet.getOverUnderSelection(), total, bet.getTotalGoalsValue());
    }

    private boolean isTotalGoalsTeamBetWon(Bet bet, int homeScore, int awayScore) {
        double teamScore = HOME.equalsIgnoreCase(bet.getTeam()) ? (double) homeScore : (double) awayScore;
        return isOverUnderBetWon(bet.getOverUnderSelection(), teamScore, bet.getTotalGoalsValue());
    }

    private boolean isOverUnderBetWon(String overUnderSelection, double score, double targetValue) {
        if (OVER.equalsIgnoreCase(overUnderSelection)) {
            return score > targetValue;
        } else if (UNDER.equalsIgnoreCase(overUnderSelection)) {
            return score < targetValue;
        }
        return false;
    }

    private void updateBetStatus(Bet bet, boolean won) {
        BetStatus newStatus = won ? BetStatus.WON : BetStatus.LOST;
        Bet updatedBet = bet.toBuilder()
            .status(newStatus)
            .settledAt(LocalDateTime.now())
            .build();
        betPersistenceRepository.save(updatedBet);
    }

    private void distributeWinnings(Bet bet) {
        User user = userPersistenceRepository.findById(bet.getUserId())
            .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + bet.getUserId()));
        User updatedUser = user.toBuilder()
            .balance(user.getBalance() + bet.getPotentialWinnings())
            .build();
        userPersistenceRepository.save(updatedUser);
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

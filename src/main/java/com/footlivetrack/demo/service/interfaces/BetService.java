// service/interfaces/BetService.java
package com.footlivetrack.demo.service.interfaces;

import com.footlivetrack.demo.domain.Bet;
import com.footlivetrack.demo.dto.BetResponse;
import com.footlivetrack.demo.dto.PlaceBetRequest;
import java.util.List;

public interface BetService {
    BetResponse placeBet(Long userId, PlaceBetRequest request);
    BetResponse getBetById(Long betId, Long userId);
    List<BetResponse> getUserBets(Long userId);
    List<BetResponse> getMatchBets(Long matchId);
    void cancelBet(Long betId, Long userId);
    void settleBet(Long betId, Double winnings);
    List<BetResponse> getPendingBets();
    void settleBetsForMatch(Long matchId);
    List<BetResponse> getAllBets();
}
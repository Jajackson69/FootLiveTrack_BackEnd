package com.footlivetrack.demo.repository.interfaces;

import com.footlivetrack.demo.domain.Bet;
import java.util.List;
import java.util.Optional;

public interface BetPersistenceRepository {
    Bet save(Bet bet);
    List<Bet> findAll();
    Optional<Bet> findById(Long id);
    List<Bet> findByUserId(Long userId);
    List<Bet> findByMatchId(Long matchId);
    void deleteById(Long id);
}

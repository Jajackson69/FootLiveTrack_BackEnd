package com.footlivetrack.demo.repository.interfaces;

import com.footlivetrack.demo.entity.Bet;
import com.footlivetrack.demo.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BetRepository extends JpaRepository<Bet, Long> {
    List<Bet> findByUser(UserEntity user);
    List<Bet> findByUserId(Long userId);
    List<Bet> findByMatchId(Long matchId);
    boolean existsByUserIdAndMatchId(Long userId, Long matchId);
}

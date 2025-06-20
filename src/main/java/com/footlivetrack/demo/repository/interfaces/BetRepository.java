package com.footlivetrack.demo.repository.interfaces;

import com.footlivetrack.demo.entity.BetEntity;
import com.footlivetrack.demo.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BetRepository extends JpaRepository<BetEntity, Long> {
    List<BetEntity> findByUser(UserEntity user);
    List<BetEntity> findByUserId(Long userId);
    List<BetEntity> findByMatchId(Long matchId);
    boolean existsByUserIdAndMatchId(Long userId, Long matchId);
}

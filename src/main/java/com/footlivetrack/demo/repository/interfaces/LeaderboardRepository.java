// repository/interfaces/LeaderboardRepository.java
package com.footlivetrack.demo.repository.interfaces;

import com.footlivetrack.demo.entity.LeaderboardEntryEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface LeaderboardRepository extends JpaRepository<LeaderboardEntryEntity, Long> {
    List<LeaderboardEntryEntity> findAllByOrderByTotalWinningsDesc(Pageable pageable);
}
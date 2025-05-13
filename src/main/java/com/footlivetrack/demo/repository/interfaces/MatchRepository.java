package com.footlivetrack.demo.repository.interfaces;

import com.footlivetrack.demo.entity.MatchEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MatchRepository extends JpaRepository<MatchEntity, Long> {
    List<MatchEntity> findByLiveTrue();
}

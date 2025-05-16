package com.footlivetrack.demo.repository.interfaces;

import com.footlivetrack.demo.domain.Match;
import java.util.List;
import java.util.Optional;

public interface MatchPersistenceRepository {
    Match save(Match match);
    List<Match> findAll();
    Optional<Match> findById(Long id);
    List<Match> findByLiveTrue();
    void deleteById(Long id);
}

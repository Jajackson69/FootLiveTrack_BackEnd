package com.footlivetrack.demo.service.interfaces;

import com.footlivetrack.demo.domain.Match;
import java.util.List;
import java.util.Optional;

public interface MatchService {
    Match createMatch(Match toCreate);
    List<Match> getAllMatches();
    Optional<Match> getMatchById(Long id);
    List<Match> getLiveMatches();
    void deleteMatch(Long id);
    Match updateMatch(Match toUpdate);
}
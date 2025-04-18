package com.footlivetrack.demo.repository;

import com.footlivetrack.demo.entity.Match;
import java.util.List;
import java.util.Optional;

public interface IMatchRepository {
    void addMatch(Match match);
    List<Match> getAllMatches();
    Optional<Match> getMatchById(long id);
    List<Match> getLiveMatches();
    boolean deleteMatch(long id);
}

package com.footlivetrack.demo.service.interfaces;

import com.footlivetrack.demo.entity.Match;

import java.util.List;
import java.util.Optional;

public interface MatchService {

    List<Match> getAllMatches();

    void createMatch(Match match);

    Optional<Match> getMatchById(long id);

    List<Match> getLiveMatches();

    boolean deleteMatch(long id);
}

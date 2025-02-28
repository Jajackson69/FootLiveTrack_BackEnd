package com.footlivetrack.demo.service;

import com.footlivetrack.demo.model.Match;

import java.util.List;

public interface MatchService {
    List<Match> getAllMatches();
    Match getMatchById(Long id);
    Match createMatch(Match match);
    Match updateMatch(Long id, Match match);
    void deleteMatch(Long id);
    List<Match> getLiveMatches();
}
package com.footlivetrack.demo.service;

import com.footlivetrack.demo.model.Match;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class MatchServiceImplTest {

    private final List<Match> matches = new ArrayList<>();

    public Match createMatch(String homeTeam, String awayTeam, int homeScore, int awayScore, LocalDateTime matchTime, boolean isLive) {
        Match match = new Match();
        match.setId((long) (matches.size() + 1));  // Simple auto increment for testing
        match.setHomeTeam(homeTeam);
        match.setAwayTeam(awayTeam);
        match.setHomeScore(homeScore);
        match.setAwayScore(awayScore);
        match.setMatchTime(matchTime);
        match.setLive(isLive);
        matches.add(match);
        return match;
    }

    public List<Match> getAllMatches() {
        return matches;
    }

    public Optional<Match> getMatchById(Long id) {
        return matches.stream().filter(match -> match.getId() == id).findFirst();
    }

    public List<Match> getLiveMatches() {
        List<Match> liveMatches = new ArrayList<>();
        for (Match match : matches) {
            if (match.isLive()) {
                liveMatches.add(match);
            }
        }
        return liveMatches;
    }

    public Match updateMatch(Long id, Match updatedMatch) {
        Match match = getMatchById(id).orElseThrow(() -> new RuntimeException("Match not found"));
        match.setHomeTeam(updatedMatch.getHomeTeam());
        match.setAwayTeam(updatedMatch.getAwayTeam());
        match.setHomeScore(updatedMatch.getHomeScore());
        match.setAwayScore(updatedMatch.getAwayScore());
        match.setMatchTime(updatedMatch.getMatchTime());
        match.setLive(updatedMatch.isLive());
        return match;
    }

    public void deleteMatch(Long id) {
        matches.removeIf(match -> match.getId() == id);

    }
}


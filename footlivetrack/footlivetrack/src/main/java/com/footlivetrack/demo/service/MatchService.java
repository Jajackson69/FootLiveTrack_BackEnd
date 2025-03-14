package com.footlivetrack.demo.service;

import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.repository.MatchRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MatchService {
    private final MatchRepository matchRepository;

    public MatchService(MatchRepository matchRepository) {
        this.matchRepository = matchRepository;
    }

    public void createMatch(String homeTeam, String awayTeam, int homeScore, int awayScore, LocalDateTime matchTime, boolean isLive) {
        Match match = new Match();
        match.setHomeTeam(homeTeam);
        match.setAwayTeam(awayTeam);
        match.setHomeScore(homeScore);
        match.setAwayScore(awayScore);
        match.setMatchTime(matchTime);
        match.setLive(isLive);
        matchRepository.addMatch(match);
    }


    public List<Match> getAllMatches() {
        return matchRepository.getAllMatches();
    }

    public Optional<Match> getMatchById(long id) {
        return matchRepository.getMatchById(id);
    }

    // Get live matches
    public List<Match> getLiveMatches() {
        return matchRepository.getLiveMatches();
    }
    public boolean deleteMatch(long id) {
        Optional<Match> match = matchRepository.getMatchById(id);
        if (match.isPresent()) {
            matchRepository.deleteMatch(id);
            return true;
        } else {
            return false;
        }
    }

}

package com.footlivetrack.demo.service;

import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.repository.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor  // Lombok to generate the constructor for final fields
public class MatchServiceImpl implements MatchService {

    private final MatchRepository matchRepository;

    @Override
    public List<Match> getAllMatches() {
        return matchRepository.findAll();
    }

    @Override
    public Match getMatchById(Long id) {
        return matchRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Match not found with id: " + id));
    }

    @Override
    public Match createMatch(Match match) {
        return matchRepository.save(match);
    }

    @Override
    public Match updateMatch(Long id, Match matchDetails) {
        Match match = getMatchById(id);

        match.setHomeTeam(matchDetails.getHomeTeam());
        match.setAwayTeam(matchDetails.getAwayTeam());
        match.setHomeScore(matchDetails.getHomeScore());
        match.setAwayScore(matchDetails.getAwayScore());
        match.setMatchTime(matchDetails.getMatchTime());
        match.setLive(matchDetails.isLive());

        return matchRepository.save(match);
    }

    @Override
    public void deleteMatch(Long id) {
        // Check if match exists then delete, to prevent bugs
        getMatchById(id);
        matchRepository.deleteById(id);
    }

    @Override
    public List<Match> getLiveMatches() {
        return matchRepository.findLiveMatches();
    }
}

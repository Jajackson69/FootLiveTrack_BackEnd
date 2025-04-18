package com.footlivetrack.demo.repository;

import com.footlivetrack.demo.entity.Match;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class MatchRepository implements IMatchRepository {
    private final List<Match> matches = new ArrayList<>();
    private long currentId = 1;

    @Override
    public void addMatch(Match match) {
        match.setId(currentId++);
        matches.add(match);
    }

    @Override
    public List<Match> getAllMatches() {
        return matches;
    }

    @Override
    public Optional<Match> getMatchById(long id) {
        return matches.stream().filter(match -> match.getId() == id).findFirst();
    }

    @Override
    public List<Match> getLiveMatches() {
        return matches.stream().filter(Match::isLive).toList();
    }

    @Override
    public boolean deleteMatch(long id) {
        Optional<Match> match = getMatchById(id);
        return match.map(matches::remove).orElse(false);
    }
}

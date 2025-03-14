package com.footlivetrack.demo.repository;

import com.footlivetrack.demo.model.Match;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Repository
public class MatchRepository {
    private List<Match> matches = new ArrayList<>();
    private long currentId = 1;

    public void addMatch(Match match) {
        match.setId(currentId++);
        matches.add(match);

        System.out.println("Match ID: " + match.getId());
    }


    public List<Match> getAllMatches() {
        return matches;
    }

    public Optional<Match> getMatchById(long id) {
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
    public boolean deleteMatch(long id) {
        Optional<Match> match = getMatchById(id);
        if (match.isPresent()) {
            matches.remove(match.get());
            return true;
        } else {
            return false;
        }
    }
}

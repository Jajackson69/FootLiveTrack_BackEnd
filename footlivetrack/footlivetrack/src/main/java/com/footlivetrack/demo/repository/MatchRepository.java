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
        match.setId(currentId++);  // Automatically set ID
        matches.add(match);

        // Print the ID of the match after it's added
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
        Optional<Match> match = getMatchById(id);  // Find the match by ID
        if (match.isPresent()) {
            matches.remove(match.get());  // Remove the match from the list
            return true;  // Return true if deletion was successful
        } else {
            return false;  // Return false if match doesn't exist
        }
    }
}

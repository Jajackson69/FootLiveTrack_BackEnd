package com.footlivetrack.demo.validation;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.exception.ValidationException;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Objects;

@Component
public class MatchValidator {
    public void validateMatch(Match match) {
        validateTeams(match.getHomeTeam(), match.getAwayTeam());
        validateMatchTime(match.getMatchTime());
        validateOdds(match.getOddsHome(), "Home odds");
        validateOdds(match.getOddsDraw(), "Draw odds");
        validateOdds(match.getOddsAway(), "Away odds");
        validateLeague(match.getLeague());
    }

    public void validateMatchUpdate(Match existingMatch, Match updatedMatch) {
        // First perform standard validation (skip match time check for updates)
        validateTeams(updatedMatch.getHomeTeam(), updatedMatch.getAwayTeam());
        validateOdds(updatedMatch.getOddsHome(), "Home odds");
        validateOdds(updatedMatch.getOddsDraw(), "Draw odds");
        validateOdds(updatedMatch.getOddsAway(), "Away odds");
        validateLeague(updatedMatch.getLeague());
        // Then check if anything has actually changed
        if (areMatchesEqual(existingMatch, updatedMatch)) {
            throw new ValidationException("No changes detected. The match data is identical to the existing data.");
        }
    }

    private boolean areMatchesEqual(Match match1, Match match2) {
        return Objects.equals(match1.getHomeTeam(), match2.getHomeTeam()) &&
               Objects.equals(match1.getAwayTeam(), match2.getAwayTeam()) &&
               Objects.equals(match1.getHomeScore(), match2.getHomeScore()) &&
               Objects.equals(match1.getAwayScore(), match2.getAwayScore()) &&
               Objects.equals(match1.getMatchTime(), match2.getMatchTime()) &&
               match1.isLive() == match2.isLive() &&
               Objects.equals(match1.getLeague(), match2.getLeague()) &&
               Double.compare(match1.getOddsHome(), match2.getOddsHome()) == 0 &&
               Double.compare(match1.getOddsDraw(), match2.getOddsDraw()) == 0 &&
               Double.compare(match1.getOddsAway(), match2.getOddsAway()) == 0;
    }
    
    private void validateTeams(String homeTeam, String awayTeam) {
        if (homeTeam == null || homeTeam.trim().isEmpty()) {
            throw new ValidationException("Home team name is required");
        }
        
        if (awayTeam == null || awayTeam.trim().isEmpty()) {
            throw new ValidationException("Away team name is required");
        }
        
        if (homeTeam.equalsIgnoreCase(awayTeam)) {
            throw new ValidationException("Home team and away team cannot be the same");
        }
    }
    
    private void validateMatchTime(LocalDateTime matchTime) {
        if (matchTime == null) {
            throw new ValidationException("Match time is required");
        }
        
        LocalDateTime now = LocalDateTime.now();
        if (matchTime.isBefore(now)) {
            throw new ValidationException("Match time cannot be in the past. Current time: " + now + ", Match time: " + matchTime);
        }
    }
    
    private void validateOdds(double odds, String oddsName) {
        if (odds <= 1.0) {
            throw new ValidationException(oddsName + " must be greater than 1.0");
        }
    }
    
    private void validateLeague(String league) {
        if (league == null || league.trim().isEmpty()) {
            throw new ValidationException("League name is required");
        }
    }
}

package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;

    // Constructor-based dependency injection
    @Autowired
    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    // Create a match
    @PostMapping
    public Match createMatch(@RequestBody Match match) {
        matchService.createMatch(match.getHomeTeam(), match.getAwayTeam(), match.getHomeScore(),
                match.getAwayScore(), match.getMatchTime(), match.isLive());
        return match;  // Return the match object
    }


    // Get all matches
    @GetMapping
    public List<Match> getAllMatches() {
        return matchService.getAllMatches();
    }

    // Get match by ID
    @GetMapping("/{id}")
    public Optional<Match> getMatchById(@PathVariable long id) {
        return matchService.getMatchById(id);
    }

    // Get live matches
    @GetMapping("/live")
    public List<Match> getLiveMatches() {
        return matchService.getLiveMatches();
    }
    @DeleteMapping("/{id}")
    public String deleteMatch(@PathVariable long id) {
        boolean deleted = matchService.deleteMatch(id);
        if (deleted) {
            return "Match deleted successfully.";
        } else {
            return "Match not found.";
        }
    }

}

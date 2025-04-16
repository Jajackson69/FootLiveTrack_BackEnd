package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.dto.MatchDTO;
import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.service.MatchService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;

    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    private MatchDTO convertToDTO(Match match) {
        return MatchDTO.builder()
                .id(match.getId())
                .homeTeam(match.getHomeTeam())
                .awayTeam(match.getAwayTeam())
                .homeScore(match.getHomeScore())
                .awayScore(match.getAwayScore())
                .matchTime(match.getMatchTime())
                .isLive(match.isLive())
                .imageUrl(match.getImageUrl())
                .league(match.getLeague())
                .oddsHome(match.getOddsHome())
                .oddsDraw(match.getOddsDraw())
                .oddsAway(match.getOddsAway())
                .build();
    }

    @PostMapping
    public ResponseEntity<MatchDTO> createMatch(@RequestBody Match match) {
        matchService.createMatch(match);
        MatchDTO matchDTO = convertToDTO(match);
        return new ResponseEntity<>(matchDTO, HttpStatus.CREATED);
    }

    @GetMapping
    public List<MatchDTO> getAllMatches() {
        return matchService.getAllMatches().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchDTO> getMatchById(@PathVariable long id) {
        Optional<Match> match = matchService.getMatchById(id);
        return match.map(m -> ResponseEntity.ok(convertToDTO(m)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/live")
    public List<MatchDTO> getLiveMatches() {
        return matchService.getLiveMatches().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMatch(@PathVariable long id) {
        boolean deleted = matchService.deleteMatch(id);
        return deleted ? ResponseEntity.ok("Match deleted successfully.")
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Match not found.");
    }
}

package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.dto.MatchDTO;
import com.footlivetrack.demo.entity.Match;
import com.footlivetrack.demo.service.impl.MatchServiceImpl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchServiceImpl matchServiceImpl;

    public MatchController(MatchServiceImpl matchServiceImpl) {
        this.matchServiceImpl = matchServiceImpl;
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
        matchServiceImpl.createMatch(match);
        MatchDTO matchDTO = convertToDTO(match);
        return new ResponseEntity<>(matchDTO, HttpStatus.CREATED);
    }

    @GetMapping
    public List<MatchDTO> getAllMatches() {
        return matchServiceImpl.getAllMatches().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchDTO> getMatchById(@PathVariable long id) {
        Optional<Match> match = matchServiceImpl.getMatchById(id);
        return match.map(m -> ResponseEntity.ok(convertToDTO(m)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/live")
    public List<MatchDTO> getLiveMatches() {
        return matchServiceImpl.getLiveMatches().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMatch(@PathVariable long id) {
        boolean deleted = matchServiceImpl.deleteMatch(id);
        return deleted ? ResponseEntity.ok("Match deleted successfully.")
                : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Match not found.");
    }

    @PutMapping("/{id}")
    public ResponseEntity<MatchDTO> updateMatch(@PathVariable long id, @RequestBody Match updatedMatch) {
        Optional<Match> matchOpt = matchServiceImpl.getMatchById(id);
        if (matchOpt.isPresent()) {
            Match match = matchOpt.get();
            match.setHomeScore(updatedMatch.getHomeScore());
            match.setAwayScore(updatedMatch.getAwayScore());
            match.setLive(updatedMatch.isLive());
            match.setMatchTime(updatedMatch.getMatchTime());
            match.setOddsHome(updatedMatch.getOddsHome());
            match.setOddsDraw(updatedMatch.getOddsDraw());
            match.setOddsAway(updatedMatch.getOddsAway());
            match.setImageUrl(updatedMatch.getImageUrl());
            match.setLeague(updatedMatch.getLeague());

            // ici, tu peux envoyer aussi un message WebSocket de mise à jour
            return ResponseEntity.ok(convertToDTO(match));
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    @GetMapping("/search")
    public List<MatchDTO> searchMatches(@RequestParam(required = false) String team,
                                        @RequestParam(required = false) String league) {
        return matchServiceImpl.getAllMatches().stream()
                .filter(m -> (team == null || m.getHomeTeam().equalsIgnoreCase(team) || m.getAwayTeam().equalsIgnoreCase(team)) &&
                        (league == null || m.getLeague().equalsIgnoreCase(league)))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

}

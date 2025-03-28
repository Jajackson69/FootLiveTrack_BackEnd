package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.dto.MatchDTO;
import com.footlivetrack.demo.service.MatchService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/matches")
public class MatchController {

    private final MatchService matchService;

    @Autowired
    public MatchController(MatchService matchService) {
        this.matchService = matchService;
    }

    // Create a new match using MatchDTO
    @PostMapping
    public ResponseEntity<MatchDTO> createMatch(@RequestBody MatchDTO matchDTO) {
        matchService.createMatch(matchDTO);
        return new ResponseEntity<>(matchDTO, HttpStatus.CREATED);
    }

    // Get all matches using MatchDTO
    @GetMapping
    public List<MatchDTO> getAllMatches() {
        return matchService.getAllMatches();
    }

    // Get a match by ID using MatchDTO
    @GetMapping("/{id}")
    public ResponseEntity<MatchDTO> getMatchById(@PathVariable long id) {
        var match = matchService.getMatchById(id);
        return match.map(ResponseEntity::ok).orElseGet(() -> ResponseEntity.notFound().build());
    }

    // Get live matches using MatchDTO
    @GetMapping("/live")
    public List<MatchDTO> getLiveMatches() {
        return matchService.getLiveMatches();
    }

    // Delete a match by ID
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteMatch(@PathVariable long id) {
        boolean deleted = matchService.deleteMatch(id);
        return deleted ? ResponseEntity.ok("Match deleted successfully.") : ResponseEntity.status(HttpStatus.NOT_FOUND).body("Match not found.");
    }
}

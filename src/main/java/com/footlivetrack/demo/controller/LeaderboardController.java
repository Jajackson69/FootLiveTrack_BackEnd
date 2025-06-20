// CONTROLLER: LeaderboardController.java
package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.dto.LeaderboardEntryDTO;
import com.footlivetrack.demo.service.interfaces.LeaderboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/leaderboard")
@RequiredArgsConstructor
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    @GetMapping("/top")
    public ResponseEntity<List<LeaderboardEntryDTO>> getTopWinners(@RequestParam(defaultValue = "10") int limit) {
        return ResponseEntity.ok(leaderboardService.getTopWinners(limit));
    }
}
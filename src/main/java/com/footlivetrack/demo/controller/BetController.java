package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.configuration.CustomUserDetails;
import com.footlivetrack.demo.dto.BetResponse;
import com.footlivetrack.demo.dto.PlaceBetRequest;
import com.footlivetrack.demo.service.interfaces.BetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bets")
@RequiredArgsConstructor
public class BetController {

    private final BetService betService;

    @PostMapping
    public ResponseEntity<BetResponse> placeBet(
            @Valid @RequestBody PlaceBetRequest request,
            Authentication authentication) {
        
        Object principal = authentication.getPrincipal();
        Long userId;
        
        if (principal instanceof CustomUserDetails) {
            userId = ((CustomUserDetails) principal).getUserEntity().getId();
        } else {
            throw new IllegalStateException("Unexpected principal type: " + principal.getClass().getName());
        }
        
        BetResponse response = betService.placeBet(userId, request);
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<BetResponse>> getUserBets(@PathVariable Long userId) {
        List<BetResponse> bets = betService.getUserBets(userId);
        return ResponseEntity.ok(bets);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/all")
    public ResponseEntity<List<BetResponse>> getAllBets() {
        List<BetResponse> bets = betService.getAllBets();
        return ResponseEntity.ok(bets);
    }
}

package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.configuration.CustomUserDetails;
import com.footlivetrack.demo.dto.BetResponse;
import com.footlivetrack.demo.dto.PlaceBetRequest;
import com.footlivetrack.demo.service.BetService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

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
    
}

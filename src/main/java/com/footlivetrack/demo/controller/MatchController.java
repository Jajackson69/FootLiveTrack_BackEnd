package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.dto.MatchRequestDTO;
import com.footlivetrack.demo.dto.MatchResponseDTO;
import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.exception.ErrorResponse;
import com.footlivetrack.demo.exception.ResourceNotFoundException;
import com.footlivetrack.demo.exception.ValidationException;
import com.footlivetrack.demo.service.interfaces.MatchService;
import com.footlivetrack.demo.service.mapper.MatchMapper;
import com.footlivetrack.demo.validation.MatchValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.access.prepost.PreAuthorize;

@RestController
@RequestMapping("/api/matches")
@RequiredArgsConstructor
public class MatchController {
    private final MatchService service;
    private final MatchValidator matchValidator;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<?> create(@RequestBody MatchRequestDTO dto) {
        try {
            Match domain = MatchMapper.toDomain(dto);
            
            // Validate the match data
            matchValidator.validateMatch(domain);
            
            Match saved = service.createMatch(domain);
            MatchResponseDTO res = MatchMapper.toResponseDTO(saved);
            return ResponseEntity.created(URI.create("/api/matches/" + res.getId())).body(res);
        } catch (ValidationException ex) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Failed to create match: " + ex.getMessage()));
        }
    }

    @GetMapping
    public ResponseEntity<?> all() {
        try {
            List<MatchResponseDTO> matches = service.getAllMatches().stream()
                    .map(MatchMapper::toResponseDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(matches);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Failed to retrieve matches: " + ex.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getById(@PathVariable Long id) {
        try {
            return service.getMatchById(id)
                    .map(MatchMapper::toResponseDTO)
                    .map(ResponseEntity::ok)
                    .orElseThrow(() -> new ResourceNotFoundException("Match", "id", id));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Failed to retrieve match: " + ex.getMessage()));
        }
    }

    @GetMapping("/live")
    public ResponseEntity<?> live() {
        try {
            List<MatchResponseDTO> liveMatches = service.getLiveMatches().stream()
                    .map(MatchMapper::toResponseDTO)
                    .collect(Collectors.toList());
            return ResponseEntity.ok(liveMatches);
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Failed to retrieve live matches: " + ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<?> update(
            @PathVariable Long id,
            @RequestBody MatchRequestDTO dto) {
        try {
            // Check if match exists
            java.util.Optional<Match> existingMatchOpt = service.getMatchById(id);
            if (existingMatchOpt.isEmpty()) {
                throw new ResourceNotFoundException("Match", "id", id);
            }
            
            Match existingMatch = existingMatchOpt.get();
            Match toUpdate = MatchMapper.toDomain(dto).toBuilder().id(id).build();
            
            // Enhanced validation for updates - checks if anything changed and validates all fields
            matchValidator.validateMatchUpdate(existingMatch, toUpdate);
            
            Match updated = service.updateMatch(toUpdate);
            return ResponseEntity.ok(MatchMapper.toResponseDTO(updated));
        } catch (ValidationException ex) {
            return ResponseEntity.badRequest()
                .body(new ErrorResponse(HttpStatus.BAD_REQUEST.value(), ex.getMessage()));
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Failed to update match: " + ex.getMessage()));
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<?> delete(@PathVariable Long id) {
        try {
            // Check if match exists
            if (!service.getMatchById(id).isPresent()) {
                throw new ResourceNotFoundException("Match", "id", id);
            }
            
            service.deleteMatch(id);
            return ResponseEntity.noContent().build();
        } catch (ResourceNotFoundException ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                .body(new ErrorResponse(HttpStatus.NOT_FOUND.value(), ex.getMessage()));
        } catch (Exception ex) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(new ErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR.value(), "Failed to delete match: " + ex.getMessage()));
        }
    }
}

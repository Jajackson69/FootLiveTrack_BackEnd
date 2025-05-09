package com.footlivetrack.demo.controller;

import com.footlivetrack.demo.dto.MatchRequestDTO;
import com.footlivetrack.demo.dto.MatchResponseDTO;
import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.service.interfaces.MatchService;
import com.footlivetrack.demo.service.mapper.MatchMapper;
import lombok.RequiredArgsConstructor;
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

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<MatchResponseDTO> create(@RequestBody MatchRequestDTO dto) {
        Match domain = MatchMapper.toDomain(dto);
        Match saved = service.createMatch(domain);
        MatchResponseDTO res = MatchMapper.toResponseDTO(saved);
        return ResponseEntity.created(URI.create("/api/matches/" + res.getId())).body(res);
    }

    @GetMapping
    public List<MatchResponseDTO> all() {
        return service.getAllMatches().stream()
                .map(MatchMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MatchResponseDTO> getById(@PathVariable Long id) {
        return service.getMatchById(id)
                .map(MatchMapper::toResponseDTO)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/live")
    public List<MatchResponseDTO> live() {
        return service.getLiveMatches().stream()
                .map(MatchMapper::toResponseDTO)
                .collect(Collectors.toList());
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<MatchResponseDTO> update(
            @PathVariable Long id,
            @RequestBody MatchRequestDTO dto) {
        Match toUpdate = MatchMapper.toDomain(dto).toBuilder().id(id).build();
        Match updated = service.updateMatch(toUpdate);
        return ResponseEntity.ok(MatchMapper.toResponseDTO(updated));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteMatch(id);
        return ResponseEntity.noContent().build();
    }
}

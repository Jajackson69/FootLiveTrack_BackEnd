package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.repository.MatchRepository;
import com.footlivetrack.demo.service.interfaces.MatchService;
import com.footlivetrack.demo.service.mapper.MatchMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MatchServiceImpl implements MatchService {
    private final MatchRepository repo;
    private final SimpMessagingTemplate messaging;

    @Override
    public Match createMatch(Match toCreate) {
        MatchEntity saved = repo.save(MatchMapper.toEntity(toCreate));
        Match domain = MatchMapper.toDomain(saved);
        messaging.convertAndSend("/topic/matches", domain);
        return domain;
    }

    @Override
    public List<Match> getAllMatches() {
        return repo.findAll().stream()
                .map(MatchMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Match> getMatchById(Long id) {
        return repo.findById(id).map(MatchMapper::toDomain);
    }

    @Override
    public List<Match> getLiveMatches() {
        return repo.findByLiveTrue().stream()
                .map(MatchMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public void deleteMatch(Long id) {
        repo.deleteById(id);
        messaging.convertAndSend("/topic/matches", "deleted:" + id);
    }

    @Override
    public Match updateMatch(Match toUpdate) {
        MatchEntity updated = repo.save(MatchMapper.toEntity(toUpdate));
        Match domain = MatchMapper.toDomain(updated);
        messaging.convertAndSend("/topic/matches", domain);
        return domain;
    }
}
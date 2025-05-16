package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.repository.interfaces.MatchPersistenceRepository;
import com.footlivetrack.demo.service.interfaces.MatchService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MatchServiceImpl implements MatchService {
    private final MatchPersistenceRepository matchPersistenceRepository;
    private final SimpMessagingTemplate messaging;

    public MatchServiceImpl(MatchPersistenceRepository matchPersistenceRepository, SimpMessagingTemplate messaging) {
        this.matchPersistenceRepository = matchPersistenceRepository;
        this.messaging = messaging;
    }

    @Override
    public Match createMatch(Match toCreate) {
        // Save the match and get the persisted entity with ID
        Match savedMatch = matchPersistenceRepository.save(toCreate);
        // Send notification about the new match
        messaging.convertAndSend("/topic/matches", savedMatch);
        // Return the saved match with ID
        return savedMatch;
    }

    @Override
    public List<Match> getAllMatches() {
        return matchPersistenceRepository.findAll();
    }

    @Override
    public Optional<Match> getMatchById(Long id) {
        return matchPersistenceRepository.findById(id);
    }

    @Override
    public List<Match> getLiveMatches() {
        return matchPersistenceRepository.findByLiveTrue();
    }

    @Override
    public void deleteMatch(Long id) {
        matchPersistenceRepository.deleteById(id);
        messaging.convertAndSend("/topic/matches", "deleted:" + id);
    }

    @Override
    public Match updateMatch(Match toUpdate) {
        // Save the match and get the persisted entity with ID
        Match savedMatch = matchPersistenceRepository.save(toUpdate);
        // Send notification about the updated match
        messaging.convertAndSend("/topic/matches", savedMatch);
        // Return the saved match with ID
        return savedMatch;
    }
}

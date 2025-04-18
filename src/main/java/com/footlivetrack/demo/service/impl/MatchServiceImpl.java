package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.entity.Match;
import com.footlivetrack.demo.service.interfaces.MatchService;
import com.footlivetrack.demo.repository.IMatchRepository;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class MatchServiceImpl implements MatchService {

    private final IMatchRepository matchRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public MatchServiceImpl(IMatchRepository matchRepository, SimpMessagingTemplate messagingTemplate) {
        this.matchRepository = matchRepository;
        this.messagingTemplate = messagingTemplate;
    }

    @Override
    public List<Match> getAllMatches() {
        return matchRepository.getAllMatches();
    }

    @Override
    public void createMatch(Match match) {
        matchRepository.addMatch(match);
        messagingTemplate.convertAndSend("/topic/matches", match);
    }

    @Override
    public Optional<Match> getMatchById(long id) {
        return matchRepository.getMatchById(id);
    }

    @Override
    public List<Match> getLiveMatches() {
        return matchRepository.getLiveMatches();
    }

    @Override
    public boolean deleteMatch(long id) {
        boolean deleted = matchRepository.deleteMatch(id);
        if (deleted) {
            messagingTemplate.convertAndSend("/topic/matches", "Match with ID " + id + " deleted");
        }
        return deleted;
    }
}

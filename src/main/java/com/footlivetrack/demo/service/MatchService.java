package com.footlivetrack.demo.service;

import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.repository.IMatchRepository;
import org.springframework.stereotype.Service;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.util.List;
import java.util.Optional;

@Service
public class MatchService {

    private final IMatchRepository matchRepository;
    private final SimpMessagingTemplate messagingTemplate;

    public MatchService(IMatchRepository matchRepository, SimpMessagingTemplate messagingTemplate) {
        this.matchRepository = matchRepository;
        this.messagingTemplate = messagingTemplate;
    }

    public List<Match> getAllMatches() {
        return matchRepository.getAllMatches();
    }

    public void createMatch(Match match) {
        matchRepository.addMatch(match);
        messagingTemplate.convertAndSend("/topic/matches", match);
    }

    public Optional<Match> getMatchById(long id) {
        return matchRepository.getMatchById(id);
    }

    public List<Match> getLiveMatches() {
        return matchRepository.getLiveMatches();
    }

    public boolean deleteMatch(long id) {
        boolean deleted = matchRepository.deleteMatch(id);
        if (deleted) {
            messagingTemplate.convertAndSend("/topic/matches", "Match with ID " + id + " deleted");
        }
        return deleted;
    }
}

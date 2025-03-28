package com.footlivetrack.demo.service;

import com.footlivetrack.demo.model.Match;
import com.footlivetrack.demo.repository.MatchRepository;
import org.springframework.stereotype.Service;
import com.footlivetrack.demo.dto.MatchDTO;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import java.util.stream.Collectors;
import java.util.List;
import java.util.Optional;

@Service
public class MatchService {

    private final MatchRepository matchRepository;
    private final SimpMessagingTemplate messagingTemplate;  // WebSocket message sender

    public MatchService(MatchRepository matchRepository, SimpMessagingTemplate messagingTemplate) {
        this.matchRepository = matchRepository;
        this.messagingTemplate = messagingTemplate;
    }

    // Convert Match entity to MatchDTO
    private MatchDTO convertToDTO(Match match) {
        return MatchDTO.builder()
                .id(match.getId())
                .homeTeam(match.getHomeTeam())
                .awayTeam(match.getAwayTeam())
                .homeScore(match.getHomeScore())
                .awayScore(match.getAwayScore())
                .matchTime(match.getMatchTime())
                .isLive(match.isLive())
                .build();
    }

    // Convert MatchDTO to Match entity
    private Match convertToEntity(MatchDTO matchDTO) {
        return new Match(matchDTO.getId(), matchDTO.getHomeTeam(), matchDTO.getAwayTeam(),
                matchDTO.getHomeScore(), matchDTO.getAwayScore(), matchDTO.getMatchTime(),
                matchDTO.isLive());
    }

    // Get all matches
    public List<MatchDTO> getAllMatches() {
        List<Match> matches = matchRepository.getAllMatches();
        return matches.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Create a new match
    public void createMatch(MatchDTO matchDTO) {
        Match match = convertToEntity(matchDTO);
        matchRepository.addMatch(match);
        messagingTemplate.convertAndSend("/topic/matches", matchDTO);  // Send to WebSocket
    }

    // Get match by ID
    public Optional<MatchDTO> getMatchById(long id) {
        Optional<Match> match = matchRepository.getMatchById(id);
        return match.map(this::convertToDTO);
    }

    // Get live matches
    public List<MatchDTO> getLiveMatches() {
        List<Match> liveMatches = matchRepository.getLiveMatches();
        return liveMatches.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Delete a match by ID
    public boolean deleteMatch(long id) {
        Optional<Match> match = matchRepository.getMatchById(id);
        if (match.isPresent()) {
            matchRepository.deleteMatch(id);
            messagingTemplate.convertAndSend("/topic/matches", "Match with ID " + id + " deleted");  // Send delete notification via WebSocket
            return true;
        }
        return false;
    }
}

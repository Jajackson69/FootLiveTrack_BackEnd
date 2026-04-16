package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.repository.interfaces.MatchPersistenceRepository;
import com.footlivetrack.demo.service.interfaces.MatchService;
import com.footlivetrack.demo.service.interfaces.BetService;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class MatchServiceImpl implements MatchService {
    private final MatchPersistenceRepository matchPersistenceRepository;
    private final SimpMessagingTemplate messaging;
    private final BetService betService;

    public MatchServiceImpl(MatchPersistenceRepository matchPersistenceRepository, SimpMessagingTemplate messaging, BetService betService) {
        this.matchPersistenceRepository = matchPersistenceRepository;
        this.messaging = messaging;
        this.betService = betService;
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

    @Scheduled(fixedRate = 60000) // every 1 minute
    public void updateMatchStatuses() {
        List<Match> allMatches = matchPersistenceRepository.findAll();
        LocalDateTime now = LocalDateTime.now();

        for (Match match : allMatches) {
            updateMatchStatus(match, now);
        }
    }

    private void updateMatchStatus(Match match, LocalDateTime now) {
        Match updatedMatch = processMatchStatus(match, now);
        if (updatedMatch != null) {
            Match saved = matchPersistenceRepository.save(updatedMatch);
            notifyAndSettleBetsIfNeeded(saved);
        }
    }

    private Match processMatchStatus(Match match, LocalDateTime now) {
        Match updatedMatch = handleStaleLiveMatch(match, now);
        if (updatedMatch != null) return updatedMatch;

        updatedMatch = handleUpcomingMatch(match, now);
        if (updatedMatch != null) return updatedMatch;

        updatedMatch = handleHalftimeMatch(match, now);
        if (updatedMatch != null) return updatedMatch;

        updatedMatch = handleLiveMatch(match);
        if (updatedMatch != null) return updatedMatch;

        return null;
    }

    private Match handleStaleLiveMatch(Match match, LocalDateTime now) {
        if (match.getStatus() == Match.Status.LIVE) {
            if (now.isAfter(match.getMatchTime().plusHours(2).plusMinutes(30))) {
                return match.toBuilder()
                        .status(Match.Status.FINISHED)
                        .live(false)
                        .currentMinute(90)
                        .build();
            }
        }
        return null;
    }

    private Match handleUpcomingMatch(Match match, LocalDateTime now) {
        if (match.getStatus() == Match.Status.UPCOMING && now.isAfter(match.getMatchTime())) {
            if (now.isAfter(match.getMatchTime().plusHours(2).plusMinutes(30))) {
                return match.toBuilder()
                        .status(Match.Status.FINISHED)
                        .live(false)
                        .currentMinute(90)
                        .build();
            }
            long minutesElapsed = java.time.Duration.between(match.getMatchTime(), now).toMinutes() + 1;
            return match.toBuilder()
                    .status(Match.Status.LIVE)
                    .live(true)
                    .currentMinute((int) Math.min(minutesElapsed, 90))
                    .build();
        }
        return null;
    }

    private Match handleLiveMatch(Match match) {
        if (match.getStatus() != Match.Status.LIVE) {
            return null;
        }

        int minute = match.getCurrentMinute() + 1;

        if (minute == 46) {
            return match.toBuilder()
                    .status(Match.Status.HALFTIME)
                    .live(true)
                    .currentMinute(45)
                    .build();
        }

        if (minute <= 45 || (minute > 45 && minute <= 90)) {
            return match.toBuilder().currentMinute(minute).build();
        }

        if (minute >= 90) {
            return match.toBuilder()
                    .status(Match.Status.FINISHED)
                    .live(false)
                    .currentMinute(90)
                    .build();
        }

        return null;
    }

    private Match handleHalftimeMatch(Match match, LocalDateTime now) {
        if (match.getStatus() == Match.Status.HALFTIME) {
            LocalDateTime halftimeStart = match.getMatchTime().plusMinutes(45);
            if (now.isAfter(halftimeStart.plusMinutes(10))) {
                return match.toBuilder()
                        .status(Match.Status.LIVE)
                        .live(true)
                        .currentMinute(46)
                        .build();
            }
        }
        return null;
    }

    private void notifyAndSettleBetsIfNeeded(Match savedMatch) {
        messaging.convertAndSend("/topic/matches", savedMatch);

        if (savedMatch.getStatus() == Match.Status.FINISHED && savedMatch.getId() != null) {
            betService.settleBetsForMatch(savedMatch.getId());
        }
    }
}

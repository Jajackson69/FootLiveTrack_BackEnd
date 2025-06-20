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
            boolean changed = false;
            Match.Status status = match.getStatus();
            int minute = match.getCurrentMinute();
            // 1. Start match if time has come and it's UPCOMING
            if (status == Match.Status.UPCOMING && now.isAfter(match.getMatchTime())) {
                match = match.toBuilder().status(Match.Status.LIVE).live(true).currentMinute(1).build();
                changed = true;
            }
            // 2. If LIVE, increment minute
            else if (status == Match.Status.LIVE) {
                minute++;
                // 2a. Halftime at 45
                if (minute == 46) {
                    match = match.toBuilder().status(Match.Status.HALFTIME).live(true).currentMinute(45).build();
                    changed = true;
                }
                else if (minute <= 45 || (minute > 55 && minute <= 90)) {
                    match = match.toBuilder().currentMinute(minute).build();
                    changed = true;
                }
                // 2b. Fulltime at 90
                if (minute == 90) {
                    match = match.toBuilder().status(Match.Status.FINISHED).live(false).currentMinute(90).build();
                    changed = true;
                }
            }
            // 3. If HALFTIME, after 10 minutes, resume to LIVE
            else if (status == Match.Status.HALFTIME) {
                // Halftime is always at minute 45, so check if 10 minutes have passed since halftime started
                LocalDateTime halftimeStart = match.getMatchTime().plusMinutes(45);
                if (now.isAfter(halftimeStart.plusMinutes(10))) {
                    match = match.toBuilder().status(Match.Status.LIVE).live(true).currentMinute(46).build();
                    changed = true;
                }
            }
            // 4. If FINISHED, do nothing
            if (changed) {
                Match saved = matchPersistenceRepository.save(match);
                messaging.convertAndSend("/topic/matches", saved);
                // If match is now finished, settle bets
                if (saved.getStatus() == Match.Status.FINISHED && saved.getId() != null) {
                    betService.settleBetsForMatch(saved.getId());
                }
            }
        }
    }
}

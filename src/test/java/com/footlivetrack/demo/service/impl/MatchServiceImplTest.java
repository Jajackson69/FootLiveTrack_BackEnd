package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.repository.interfaces.MatchPersistenceRepository;
import com.footlivetrack.demo.service.interfaces.BetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class MatchServiceImplTest {

    private MatchPersistenceRepository repo;
    private SimpMessagingTemplate messaging;
    private BetService betService;
    private MatchServiceImpl service;

    @BeforeEach
    void setUp() {
        repo = mock(MatchPersistenceRepository.class);
        messaging = mock(SimpMessagingTemplate.class);
        betService = mock(BetService.class);
        service = new MatchServiceImpl(repo, messaging, betService);
    }

    @Test
    void createMatch_savesEntity_and_sendsMessage() {
        Match toCreate = Match.builder()
                .homeTeam("A").awayTeam("B").homeScore(0).awayScore(0)
                .matchTime(LocalDateTime.now()).live(false)
                .oddsHome(1.0).oddsDraw(2.0).oddsAway(3.0)
                .build();
        Match savedMatch = toCreate.toBuilder().id(100L).build();
        when(repo.save(any(Match.class))).thenReturn(savedMatch);

        Match result = service.createMatch(toCreate);

        ArgumentCaptor<Match> saveCap = ArgumentCaptor.forClass(Match.class);
        verify(repo).save(saveCap.capture());
        assertThat(saveCap.getValue().getHomeTeam()).isEqualTo("A");

        ArgumentCaptor<Match> msgCap = ArgumentCaptor.forClass(Match.class);
        verify(messaging).convertAndSend(eq("/topic/matches"), msgCap.capture());
        assertThat(msgCap.getValue().getId()).isEqualTo(100L);

        assertThat(result.getId()).isEqualTo(100L);
    }

    @Test
    void getAllMatches_returnsMappedList() {
        Match e1 = Match.builder().id(1L).homeTeam("H").awayTeam("A").build();
        when(repo.findAll()).thenReturn(Arrays.asList(e1));

        List<Match> list = service.getAllMatches();

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getId()).isEqualTo(1L);
    }

    @Test
    void getMatchById_found() {
        Match e = Match.builder().id(2L).build();
        when(repo.findById(2L)).thenReturn(Optional.of(e));

        Optional<Match> opt = service.getMatchById(2L);
        assertThat(opt).isPresent();
        assertThat(opt.get().getId()).isEqualTo(2L);
    }

    @Test
    void getMatchById_empty() {
        when(repo.findById(3L)).thenReturn(Optional.empty());

        Optional<Match> opt = service.getMatchById(3L);
        assertThat(opt).isEmpty();
    }

    @Test
    void getLiveMatches_filtersByLiveTrue() {
        Match live = Match.builder().id(4L).live(true).build();
        when(repo.findByLiveTrue()).thenReturn(Arrays.asList(live));

        List<Match> liveList = service.getLiveMatches();
        assertThat(liveList).allMatch(Match::isLive);
    }

    @Test
    void deleteMatch_deletesAndSendsDeleteMessage() {
        doNothing().when(repo).deleteById(5L);

        service.deleteMatch(5L);

        verify(repo).deleteById(5L);
        verify(messaging).convertAndSend("/topic/matches", "deleted:5");
    }

    @Test
    void updateMatch_savesAndSendsMessage() {
        Match toUpdate = Match.builder().id(6L).homeTeam("X").awayTeam("Y").homeScore(1).awayScore(1)
                .matchTime(LocalDateTime.now()).live(false).oddsHome(1).oddsDraw(1).oddsAway(1)
                .build();
        Match updatedMatch = toUpdate.toBuilder().homeScore(9).awayScore(8).build();
        when(repo.save(any(Match.class))).thenReturn(updatedMatch);

        Match result = service.updateMatch(toUpdate);

        verify(repo).save(any(Match.class));
        verify(messaging).convertAndSend(eq("/topic/matches"), any(Match.class));
        assertThat(result.getHomeScore()).isEqualTo(9);
    }
}
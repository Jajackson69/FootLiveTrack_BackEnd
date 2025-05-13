package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.repository.interfaces.MatchRepository;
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

    private MatchRepository repo;
    private SimpMessagingTemplate messaging;
    private MatchServiceImpl service;

    @BeforeEach
    void setUp() {
        repo = mock(MatchRepository.class);
        messaging = mock(SimpMessagingTemplate.class);
        service = new MatchServiceImpl(repo, messaging);
    }

    @Test
    void createMatch_savesEntity_and_sendsMessage() {
        Match toCreate = Match.builder()
                .homeTeam("A").awayTeam("B").homeScore(0).awayScore(0)
                .matchTime(LocalDateTime.now()).live(false)
                .imageUrl("url").league("L").oddsHome(1.0).oddsDraw(2.0).oddsAway(3.0)
                .build();
        MatchEntity savedEntity = MatchEntity.builder()
                .id(100L).homeTeam("A").awayTeam("B").homeScore(0).awayScore(0)
                .matchTime(toCreate.getMatchTime()).live(false)
                .imageUrl("url").league("L").oddsHome(1.0).oddsDraw(2.0).oddsAway(3.0)
                .build();
        when(repo.save(any(MatchEntity.class))).thenReturn(savedEntity);

        Match result = service.createMatch(toCreate);

        // verify persistence
        ArgumentCaptor<MatchEntity> saveCap = ArgumentCaptor.forClass(MatchEntity.class);
        verify(repo).save(saveCap.capture());
        assertThat(saveCap.getValue().getHomeTeam()).isEqualTo("A");

        // verify messaging
        ArgumentCaptor<Match> msgCap = ArgumentCaptor.forClass(Match.class);
        verify(messaging).convertAndSend(eq("/topic/matches"), msgCap.capture());
        assertThat(msgCap.getValue().getId()).isEqualTo(100L);

        // result mapping
        assertThat(result.getId()).isEqualTo(100L);
    }

    @Test
    void getAllMatches_returnsMappedList() {
        MatchEntity e1 = MatchEntity.builder().id(1L).homeTeam("H").awayTeam("A").build();
        when(repo.findAll()).thenReturn(Arrays.asList(e1));

        List<Match> list = service.getAllMatches();

        assertThat(list).hasSize(1);
        assertThat(list.get(0).getId()).isEqualTo(1L);
    }

    @Test
    void getMatchById_found() {
        MatchEntity e = MatchEntity.builder().id(2L).build();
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
        MatchEntity live = MatchEntity.builder().id(4L).live(true).build();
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
                .matchTime(LocalDateTime.now()).live(false).imageUrl(null).league("L").oddsHome(1).oddsDraw(1).oddsAway(1)
                .build();
        MatchEntity updatedEntity = MatchEntity.builder().id(6L).homeScore(9).awayScore(8)
                .homeTeam("X").awayTeam("Y").matchTime(toUpdate.getMatchTime()).live(false)
                .imageUrl(null).league("L").oddsHome(1).oddsDraw(1).oddsAway(1).build();
        when(repo.save(any(MatchEntity.class))).thenReturn(updatedEntity);

        Match result = service.updateMatch(toUpdate);

        verify(repo).save(any(MatchEntity.class));
        verify(messaging).convertAndSend(eq("/topic/matches"), any(Match.class));
        assertThat(result.getHomeScore()).isEqualTo(9);
    }
}
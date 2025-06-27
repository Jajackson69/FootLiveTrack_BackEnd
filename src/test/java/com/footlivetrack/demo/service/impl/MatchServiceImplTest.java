package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.repository.interfaces.MatchPersistenceRepository;
import com.footlivetrack.demo.service.interfaces.BetService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.messaging.simp.SimpMessagingTemplate;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MatchServiceImplTest {

    @Mock
    private MatchPersistenceRepository repo;
    
    @Mock
    private SimpMessagingTemplate messaging;
    
    @Mock
    private BetService betService;
    
    @InjectMocks
    private MatchServiceImpl service;
    
    private Match testMatch;

    @BeforeEach
    void setUp() {
        testMatch = Match.builder()
                .id(1L)
                .homeTeam("Team A")
                .awayTeam("Team B")
                .homeScore(0)
                .awayScore(0)
                .matchTime(LocalDateTime.now().plusHours(1)) // Future time by default
                .live(false)
                .league("Premier League")
                .oddsHome(1.8)
                .oddsDraw(3.5)
                .oddsAway(4.2)
                .status(Match.Status.UPCOMING)
                .currentMinute(0)
                .build();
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
    
    @Test
    void updateMatchStatuses_updatesAllMatches() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        Match upcomingMatch = testMatch.toBuilder()
                .matchTime(now.minusMinutes(1)) // Match time in the past
                .build();
        when(repo.findAll()).thenReturn(Collections.singletonList(upcomingMatch));
        when(repo.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Act
        service.updateMatchStatuses();
        
        // Assert
        verify(repo).findAll();
        verify(repo).save(any(Match.class));
        verify(messaging).convertAndSend(eq("/topic/matches"), any(Match.class));
    }
    
    @Test
    void updateMatchStatuses_upcomingToLive() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        Match upcomingMatch = testMatch.toBuilder()
                .id(1L)
                .matchTime(now.minusMinutes(1)) // Match time in the past
                .status(Match.Status.UPCOMING)
                .live(false)
                .currentMinute(0)
                .build();
        when(repo.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(repo.findAll()).thenReturn(Collections.singletonList(upcomingMatch));
        
        // Act
        service.updateMatchStatuses();
        
        // Assert
        ArgumentCaptor<Match> matchCaptor = ArgumentCaptor.forClass(Match.class);
        verify(repo).save(matchCaptor.capture());
        
        Match savedMatch = matchCaptor.getValue();
        assertThat(savedMatch.getStatus()).isEqualTo(Match.Status.LIVE);
        assertThat(savedMatch.isLive()).isTrue();
        assertThat(savedMatch.getCurrentMinute()).isEqualTo(1);
    }
    
    @Test
    void updateMatchStatuses_liveToHalftime() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime matchTime = now.minusHours(1);
        Match liveMatch = testMatch.toBuilder()
                .id(2L)
                .matchTime(matchTime)
                .status(Match.Status.LIVE)
                .live(true)
                .currentMinute(45) // At 45 minutes, should go to halftime
                .build();
        
        when(repo.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(repo.findAll()).thenReturn(Collections.singletonList(liveMatch));
        
        // Act - This should trigger the transition to HALFTIME
        service.updateMatchStatuses();
        
        // Assert
        ArgumentCaptor<Match> matchCaptor = ArgumentCaptor.forClass(Match.class);
        verify(repo).save(matchCaptor.capture());
        
        Match savedMatch = matchCaptor.getValue();
        assertThat(savedMatch.getStatus()).isEqualTo(Match.Status.HALFTIME);
        assertThat(savedMatch.isLive()).isTrue();
        assertThat(savedMatch.getCurrentMinute()).isEqualTo(45);
        
        // Verify notification was sent
        verify(messaging).convertAndSend(eq("/topic/matches"), any(Match.class));
    } 
    
    @Test
    void updateMatchStatuses_halftimeToSecondHalf() {
        // Arrange
        LocalDateTime matchTime = LocalDateTime.now().minusHours(1);
        Match halftimeMatch = testMatch.toBuilder()
                .id(3L)
                .matchTime(matchTime)
                .status(Match.Status.HALFTIME)
                .live(true)
                .currentMinute(45)
                .build();
                
        when(repo.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(repo.findAll()).thenReturn(Collections.singletonList(halftimeMatch));
        
        // Act - This will test the halftime to second half transition
        service.updateMatchStatuses();
        
        // Assert
        ArgumentCaptor<Match> matchCaptor = ArgumentCaptor.forClass(Match.class);
        verify(repo).save(matchCaptor.capture());
        
        Match savedMatch = matchCaptor.getValue();
        assertThat(savedMatch.getStatus()).isEqualTo(Match.Status.LIVE);
        assertThat(savedMatch.isLive()).isTrue();
        assertThat(savedMatch.getCurrentMinute()).isEqualTo(46);
    }
    
    @Test
    void updateMatchStatuses_liveToFinished() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime matchTime = now.minusHours(2);
        
        // Create a match that's about to finish (minute 89)
        Match liveMatch = testMatch.toBuilder()
                .id(4L)
                .matchTime(matchTime)
                .status(Match.Status.LIVE)
                .live(true)
                .currentMinute(89)
                .build();
                
        // Create the finished match that will be returned by the mock
        Match finishedMatch = liveMatch.toBuilder()
                .status(Match.Status.FINISHED)
                .live(false)
                .currentMinute(90)
                .build();
        
        // First save will be the minute update to 90, second will be the status update
        when(repo.save(any(Match.class)))
            .thenReturn(finishedMatch)  // First save returns finished match
            .thenReturn(finishedMatch); // Second save also returns finished match
            
        when(repo.findAll()).thenReturn(Collections.singletonList(liveMatch));
        
        // Act - This should trigger the transition to FINISHED
        service.updateMatchStatuses();
        
        // Assert
        ArgumentCaptor<Match> matchCaptor = ArgumentCaptor.forClass(Match.class);
        verify(repo, atLeastOnce()).save(matchCaptor.capture());
        
        // Verify the match that was saved had the correct minute
        Match savedMatch = matchCaptor.getValue();
        assertThat(savedMatch.getCurrentMinute()).isEqualTo(90);
        
        // Verify bet settlement was triggered for finished match
        verify(betService).settleBetsForMatch(4L);
        verify(messaging).convertAndSend(eq("/topic/matches"), any(Match.class));
    }
    
    @Test
    void updateMatchStatuses_notifiesAndSettlesBetsForFinishedMatch() {
        // Arrange
        LocalDateTime now = LocalDateTime.now();
        Match finishedMatch = testMatch.toBuilder()
                .id(5L)
                .matchTime(now.minusHours(2))
                .status(Match.Status.LIVE)
                .live(true)
                .currentMinute(89) // Will be updated to FINISHED
                .build();
                
        // Mock the save to return the finished match
        when(repo.save(any(Match.class))).thenAnswer(invocation -> {
            Match m = invocation.getArgument(0);
            return m.toBuilder()
                    .status(Match.Status.FINISHED)
                    .live(false)
                    .currentMinute(90)
                    .build();
        });
        when(repo.findAll()).thenReturn(Collections.singletonList(finishedMatch));
        
        // Act - This should process the match and mark it as finished
        service.updateMatchStatuses();
        
        // Assert - Verify notification and bet settlement
        verify(messaging).convertAndSend(eq("/topic/matches"), any(Match.class));
        verify(betService).settleBetsForMatch(5L);
    }
    
    @Test
    void updateMatchStatuses_onlyNotifiesForLiveMatch() {
        // Arrange
        Match liveMatch = testMatch.toBuilder()
                .id(6L)
                .status(Match.Status.LIVE)
                .live(true)
                .currentMinute(30)
                .build();
        when(repo.save(any(Match.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(repo.findAll()).thenReturn(Collections.singletonList(liveMatch));
        
        // Act
        service.updateMatchStatuses();
        
        // Assert - Verify notification but no bet settlement
        verify(messaging).convertAndSend(eq("/topic/matches"), any(Match.class));
        verifyNoInteractions(betService);
    }
}
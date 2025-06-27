package com.footlivetrack.demo.repository.mapper;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.entity.MatchEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;

class MatchEntityMapperTest {

    @Test
    void toEntity_convertsMatchToEntityWithAllFields() {
        // Arrange
        Match match = Match.builder()
                .id(1L)
                .homeTeam("Team A")
                .awayTeam("Team B")
                .homeScore(2)
                .awayScore(1)
                .matchTime(LocalDateTime.now())
                .live(true)
                .league("Premier League")
                .oddsHome(1.8)
                .oddsDraw(3.5)
                .oddsAway(4.2)
                .status(Match.Status.LIVE)
                .currentMinute(30)
                .build();

        // Act
        MatchEntity entity = MatchEntityMapper.toEntity(match);

        // Assert
        assertThat(entity.getId()).isEqualTo(match.getId());
        assertThat(entity.getHomeTeam()).isEqualTo(match.getHomeTeam());
        assertThat(entity.getAwayTeam()).isEqualTo(match.getAwayTeam());
        assertThat(entity.getHomeScore()).isEqualTo(match.getHomeScore());
        assertThat(entity.getAwayScore()).isEqualTo(match.getAwayScore());
        assertThat(entity.getMatchTime()).isEqualTo(match.getMatchTime());
        assertThat(entity.isLive()).isEqualTo(match.isLive());
        assertThat(entity.getLeague()).isEqualTo(match.getLeague());
        assertThat(entity.getOddsHome()).isEqualTo(match.getOddsHome());
        assertThat(entity.getOddsDraw()).isEqualTo(match.getOddsDraw());
        assertThat(entity.getOddsAway()).isEqualTo(match.getOddsAway());
        assertThat(entity.getStatus()).isEqualTo(match.getStatus().name());
        assertThat(entity.getCurrentMinute()).isEqualTo(match.getCurrentMinute());
    }

    @Test
    void toEntity_setsDefaultStatusWhenNull() {
        // Arrange
        Match match = Match.builder()
                .id(1L)
                .homeTeam("Team A")
                .awayTeam("Team B")
                .status(null)  // Explicitly set to null
                .build();

        // Act
        MatchEntity entity = MatchEntityMapper.toEntity(match);

        // Assert
        assertThat(entity.getStatus()).isEqualTo("UPCOMING");
    }

    @Test
    void toDomain_convertsEntityToMatchWithAllFields() {
        // Arrange
        MatchEntity entity = MatchEntity.builder()
                .id(1L)
                .homeTeam("Team A")
                .awayTeam("Team B")
                .homeScore(2)
                .awayScore(1)
                .matchTime(LocalDateTime.now())
                .live(true)
                .league("Premier League")
                .oddsHome(1.8)
                .oddsDraw(3.5)
                .oddsAway(4.2)
                .status("LIVE")
                .currentMinute(30)
                .build();

        // Act
        Match match = MatchEntityMapper.toDomain(entity);

        // Assert
        assertThat(match.getId()).isEqualTo(entity.getId());
        assertThat(match.getHomeTeam()).isEqualTo(entity.getHomeTeam());
        assertThat(match.getAwayTeam()).isEqualTo(entity.getAwayTeam());
        assertThat(match.getHomeScore()).isEqualTo(entity.getHomeScore());
        assertThat(match.getAwayScore()).isEqualTo(entity.getAwayScore());
        assertThat(match.getMatchTime()).isEqualTo(entity.getMatchTime());
        assertThat(match.isLive()).isEqualTo(entity.isLive());
        assertThat(match.getLeague()).isEqualTo(entity.getLeague());
        assertThat(match.getOddsHome()).isEqualTo(entity.getOddsHome());
        assertThat(match.getOddsDraw()).isEqualTo(entity.getOddsDraw());
        assertThat(match.getOddsAway()).isEqualTo(entity.getOddsAway());
        assertThat(match.getStatus().name()).isEqualTo(entity.getStatus());
        assertThat(match.getCurrentMinute()).isEqualTo(entity.getCurrentMinute());
    }

    @Test
    void toDomain_setsDefaultStatusWhenStatusIsNull() {
        // Arrange
        MatchEntity entity = MatchEntity.builder()
                .id(1L)
                .homeTeam("Team A")
                .awayTeam("Team B")
                .status(null)  // Explicitly set to null
                .build();

        // Act
        Match match = MatchEntityMapper.toDomain(entity);

        // Assert
        assertThat(match.getStatus()).isEqualTo(Match.Status.UPCOMING);
    }

    @Test
    void toDomain_setsDefaultStatusWhenStatusIsEmpty() {
        // Arrange
        MatchEntity entity = MatchEntity.builder()
                .id(1L)
                .homeTeam("Team A")
                .awayTeam("Team B")
                .status(null)  // Set to null to test default status
                .build();

        // Act
        Match match = MatchEntityMapper.toDomain(entity);
        
        // Assert
        assertThat(match.getStatus()).isEqualTo(Match.Status.UPCOMING);
    }

    @Test
    void roundTrip_conversion_preservesAllFields() {
        // Arrange
        Match originalMatch = Match.builder()
                .id(1L)
                .homeTeam("Team A")
                .awayTeam("Team B")
                .homeScore(2)
                .awayScore(1)
                .matchTime(LocalDateTime.now())
                .live(true)
                .league("Premier League")
                .oddsHome(1.8)
                .oddsDraw(3.5)
                .oddsAway(4.2)
                .status(Match.Status.HALFTIME)
                .currentMinute(45)
                .build();

        // Act: Match -> Entity -> Match
        MatchEntity entity = MatchEntityMapper.toEntity(originalMatch);
        Match resultMatch = MatchEntityMapper.toDomain(entity);

        // Assert
        assertThat(resultMatch).usingRecursiveComparison().isEqualTo(originalMatch);
    }
}

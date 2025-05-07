package com.footlivetrack.demo.service.mapper;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.dto.MatchRequestDTO;
import com.footlivetrack.demo.dto.MatchResponseDTO;
import com.footlivetrack.demo.entity.MatchEntity;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

class MatchMapperTest {

    @Test
    void toDomain_and_toEntity_roundTrip() {
        // Arrange: create an entity
        MatchEntity entity = MatchEntity.builder()
                .id(42L)
                .homeTeam("HT")
                .awayTeam("AT")
                .homeScore(3)
                .awayScore(2)
                .matchTime(LocalDateTime.of(2025,1,1,12,0))
                .live(true)
                .imageUrl("imgUrl")
                .league("ENG")
                .oddsHome(1.1)
                .oddsDraw(2.2)
                .oddsAway(3.3)
                .build();

        // Act: entity -> domain -> entity
        Match domain = MatchMapper.toDomain(entity);
        MatchEntity resultEntity = MatchMapper.toEntity(domain);

        // Assert: all fields preserved
        assertThat(resultEntity.getId()).isEqualTo(entity.getId());
        assertThat(resultEntity.getHomeTeam()).isEqualTo(entity.getHomeTeam());
        assertThat(resultEntity.getAwayTeam()).isEqualTo(entity.getAwayTeam());
        assertThat(resultEntity.getHomeScore()).isEqualTo(entity.getHomeScore());
        assertThat(resultEntity.getAwayScore()).isEqualTo(entity.getAwayScore());
        assertThat(resultEntity.getMatchTime()).isEqualTo(entity.getMatchTime());
        assertThat(resultEntity.isLive()).isEqualTo(entity.isLive());
        assertThat(resultEntity.getImageUrl()).isEqualTo(entity.getImageUrl());
        assertThat(resultEntity.getLeague()).isEqualTo(entity.getLeague());
        assertThat(resultEntity.getOddsHome()).isEqualTo(entity.getOddsHome());
        assertThat(resultEntity.getOddsDraw()).isEqualTo(entity.getOddsDraw());
        assertThat(resultEntity.getOddsAway()).isEqualTo(entity.getOddsAway());
    }

    @Test
    void dto_toDomain_and_toResponseDTO_roundTrip() {
        // Arrange: create request DTO
        LocalDateTime time = LocalDateTime.now().plusDays(2);
        MatchRequestDTO req = MatchRequestDTO.builder()
                .homeTeam("X")
                .awayTeam("Y")
                .matchTime(time)
                .imageUrl("u")
                .league("L1")
                .oddsHome(5.5)
                .oddsDraw(6.6)
                .oddsAway(7.7)
                .build();

        // Act: DTO -> domain -> responseDTO
        Match domain = MatchMapper.toDomain(req);
        // simulate persistence id and scores
        domain = domain.toBuilder().id(99L).homeScore(1).awayScore(0).live(false).build();
        MatchResponseDTO res = MatchMapper.toResponseDTO(domain);

        // Assert: fields from domain copied to response DTO
        assertThat(res.getId()).isEqualTo(99L);
        assertThat(res.getHomeTeam()).isEqualTo(req.getHomeTeam());
        assertThat(res.getAwayTeam()).isEqualTo(req.getAwayTeam());
        assertThat(res.getMatchTime()).isEqualTo(req.getMatchTime());
        assertThat(res.isLive()).isEqualTo(domain.isLive());
        assertThat(res.getHomeScore()).isEqualTo(1);
        assertThat(res.getAwayScore()).isEqualTo(0);
        assertThat(res.getLeague()).isEqualTo(req.getLeague());
        assertThat(res.getOddsHome()).isEqualTo(req.getOddsHome());
        assertThat(res.getOddsDraw()).isEqualTo(req.getOddsDraw());
        assertThat(res.getOddsAway()).isEqualTo(req.getOddsAway());
    }
}

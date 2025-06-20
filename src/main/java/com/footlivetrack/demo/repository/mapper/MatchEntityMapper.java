package com.footlivetrack.demo.repository.mapper;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.entity.MatchEntity;

public class MatchEntityMapper {

    // Convert Match to MatchEntity
    public static MatchEntity toEntity(Match match) {
        return MatchEntity.builder()
                .id(match.getId())
                .homeTeam(match.getHomeTeam())
                .awayTeam(match.getAwayTeam())
                .homeScore(match.getHomeScore())
                .awayScore(match.getAwayScore())
                .matchTime(match.getMatchTime())
                .live(match.isLive())
                .league(match.getLeague())
                .oddsHome(match.getOddsHome())
                .oddsDraw(match.getOddsDraw())
                .oddsAway(match.getOddsAway())
                .status(match.getStatus() != null ? match.getStatus().name() : "UPCOMING")
                .currentMinute(match.getCurrentMinute())
                .build();
    }

    // Convert MatchEntity to Match
    public static Match toDomain(MatchEntity matchEntity) {
        return Match.builder()
                .id(matchEntity.getId())
                .homeTeam(matchEntity.getHomeTeam())
                .awayTeam(matchEntity.getAwayTeam())
                .homeScore(matchEntity.getHomeScore())
                .awayScore(matchEntity.getAwayScore())
                .matchTime(matchEntity.getMatchTime())
                .live(matchEntity.isLive())
                .league(matchEntity.getLeague())
                .oddsHome(matchEntity.getOddsHome())
                .oddsDraw(matchEntity.getOddsDraw())
                .oddsAway(matchEntity.getOddsAway())
                .status(matchEntity.getStatus() != null ? Match.Status.valueOf(matchEntity.getStatus()) : Match.Status.UPCOMING)
                .currentMinute(matchEntity.getCurrentMinute())
                .build();
    }
}

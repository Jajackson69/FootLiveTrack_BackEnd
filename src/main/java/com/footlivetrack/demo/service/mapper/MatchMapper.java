package com.footlivetrack.demo.service.mapper;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.dto.MatchRequestDTO;
import com.footlivetrack.demo.dto.MatchResponseDTO;

public class MatchMapper {
    public static Match toDomain(MatchEntity e) {
        return Match.builder()
                .id(e.getId())
                .homeTeam(e.getHomeTeam())
                .awayTeam(e.getAwayTeam())
                .homeScore(e.getHomeScore())
                .awayScore(e.getAwayScore())
                .matchTime(e.getMatchTime())
                .live(e.isLive())
                .league(e.getLeague())
                .oddsHome(e.getOddsHome())
                .oddsDraw(e.getOddsDraw())
                .oddsAway(e.getOddsAway())
                .totalGoalsOddsJson(e.getTotalGoalsOddsJson())
                .totalGoalsPerTeamOddsJson(e.getTotalGoalsPerTeamOddsJson())
                .status(e.getStatus() != null ? Match.Status.valueOf(e.getStatus()) : Match.Status.UPCOMING)
                .currentMinute(e.getCurrentMinute())
                .build();
    }

    public static MatchEntity toEntity(Match domain) {
        return MatchEntity.builder()
                .id(domain.getId())
                .homeTeam(domain.getHomeTeam())
                .awayTeam(domain.getAwayTeam())
                .homeScore(domain.getHomeScore())
                .awayScore(domain.getAwayScore())
                .matchTime(domain.getMatchTime())
                .live(domain.isLive())
                .league(domain.getLeague())
                .oddsHome(domain.getOddsHome())
                .oddsDraw(domain.getOddsDraw())
                .oddsAway(domain.getOddsAway())
                .totalGoalsOddsJson(domain.getTotalGoalsOddsJson())
                .totalGoalsPerTeamOddsJson(domain.getTotalGoalsPerTeamOddsJson())
                .status(domain.getStatus() != null ? domain.getStatus().name() : "UPCOMING")
                .currentMinute(domain.getCurrentMinute())
                .build();
    }

    public static MatchResponseDTO toResponseDTO(Match domain) {
        return MatchResponseDTO.builder()
                .id(domain.getId())
                .homeTeam(domain.getHomeTeam())
                .awayTeam(domain.getAwayTeam())
                .homeScore(domain.getHomeScore())
                .awayScore(domain.getAwayScore())
                .matchTime(domain.getMatchTime())
                .live(domain.isLive())
                .league(domain.getLeague())
                .oddsHome(domain.getOddsHome())
                .oddsDraw(domain.getOddsDraw())
                .oddsAway(domain.getOddsAway())
                .totalGoalsOddsJson(domain.getTotalGoalsOddsJson())
                .totalGoalsPerTeamOddsJson(domain.getTotalGoalsPerTeamOddsJson())
                .status(domain.getStatus() != null ? domain.getStatus().name() : "UPCOMING")
                .currentMinute(domain.getCurrentMinute())
                .build();
    }

    public static Match toDomain(MatchRequestDTO dto) {
        return Match.builder()
                .homeTeam(dto.getHomeTeam())
                .awayTeam(dto.getAwayTeam())
                .homeScore(0)
                .awayScore(0)
                .matchTime(dto.getMatchTime())
                .live(false)
                .league(dto.getLeague())
                .oddsHome(dto.getOddsHome())
                .oddsDraw(dto.getOddsDraw())
                .oddsAway(dto.getOddsAway())
                .totalGoalsOddsJson(dto.getTotalGoalsOddsJson())
                .totalGoalsPerTeamOddsJson(dto.getTotalGoalsPerTeamOddsJson())
                .status(dto.getStatus() != null ? Match.Status.valueOf(dto.getStatus()) : Match.Status.UPCOMING)
                .currentMinute(dto.getCurrentMinute())
                .build();
    }
}

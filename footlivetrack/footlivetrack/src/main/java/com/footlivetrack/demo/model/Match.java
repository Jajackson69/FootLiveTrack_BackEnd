package com.footlivetrack.demo.model;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Match {
    private long id;
    private String homeTeam;
    private String awayTeam;
    private int homeScore;
    private int awayScore;
    private LocalDateTime matchTime;
    private boolean isLive;
}

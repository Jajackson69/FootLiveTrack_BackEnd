package com.footlivetrack.demo.repository;

import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.repository.interfaces.MatchRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
class MatchRepositoryTest {

    @Autowired
    private MatchRepository repo;

    @Test
    void findByLiveTrue_returnsOnlyLiveMatches() {
        // given
        MatchEntity m1 = MatchEntity.builder()
                .homeTeam("A").awayTeam("B")
                .homeScore(0).awayScore(0)
                .matchTime(LocalDateTime.now())
                .live(true)
                .imageUrl(null).league("L")
                .oddsHome(1).oddsDraw(1).oddsAway(1)
                .build();
        MatchEntity m2 = MatchEntity.builder()
                .homeTeam("C").awayTeam("D")
                .homeScore(0).awayScore(0)
                .matchTime(LocalDateTime.now())
                .live(false)
                .imageUrl(null).league("L")
                .oddsHome(1).oddsDraw(1).oddsAway(1)
                .build();
        repo.save(m1);
        repo.save(m2);

        // when
        List<MatchEntity> live = repo.findByLiveTrue();

        // then
        assertThat(live).hasSize(1)
                .extracting(MatchEntity::isLive)
                .allMatch(flag -> flag == true);
    }
}

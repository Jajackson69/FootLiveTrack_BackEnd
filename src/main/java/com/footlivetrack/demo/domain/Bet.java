    package com.footlivetrack.demo.domain;

    import lombok.Builder;
    import lombok.Getter;

    import java.time.LocalDateTime;

    @Getter
    @Builder(toBuilder = true)
    public class Bet {

        private final Long id;
        private final Long userId;
        private final Long matchId;
        private final double amount;
        private final BetType betType;
        private final double potentialWinnings;
        private final double odds;
        private final BetStatus status;
        private final LocalDateTime placedAt;
        private final LocalDateTime settledAt;
        private final Double totalGoalsValue;
        private final String overUnderSelection;
        private final String team; // 'HOME' or 'AWAY' for TOTAL_GOALS_TEAM


        public Bet withStatus(BetStatus newStatus) {
            return this.toBuilder().status(newStatus).build();
        }

        public Bet withSettledAt(LocalDateTime settledAt) {
            return this.toBuilder().settledAt(settledAt).build();
        }
    }

package com.footlivetrack.demo.repository.mapper;

import com.footlivetrack.demo.domain.Bet;
import com.footlivetrack.demo.domain.BetStatus;
import com.footlivetrack.demo.domain.BetType;
import com.footlivetrack.demo.entity.BetEntity;
import com.footlivetrack.demo.entity.BetStatusEntity;
import com.footlivetrack.demo.entity.BetTypeEntity;
import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.entity.UserEntity;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.lang.reflect.InvocationTargetException;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class BetEntityMapperTest {

    @Test
    void constructor_shouldThrowException() {
        // Since the constructor is private and throws an exception, we'll test it through reflection
        try {
            java.lang.reflect.Constructor<BetEntityMapper> constructor = 
                BetEntityMapper.class.getDeclaredConstructor();
            constructor.setAccessible(true);
            Throwable thrown = catchThrowable(constructor::newInstance);
            assertThat(thrown)
                .isInstanceOf(InvocationTargetException.class)
                .cause()
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("Utility class");
        } catch (Exception e) {
            fail("Unexpected exception", e);
        }
    }

    @Test
    void toDomain_withNullEntity_shouldReturnNull() {
        assertThat(BetEntityMapper.toDomain(null)).isNull();
    }

    @Test
    void toEntity_withNullDomain_shouldReturnNull() {
        assertThat(BetEntityMapper.toEntity(null, null, null)).isNull();
    }

    @Test
    void toDomain_shouldMapAllFields() {
        // Given
        UserEntity user = new UserEntity();
        user.setId(1L);
        
        MatchEntity match = new MatchEntity();
        match.setId(2L);
        
        LocalDateTime now = LocalDateTime.now();
        BetEntity entity = BetEntity.builder()
                .id(1L)
                .user(user)
                .match(match)
                .amount(100.0)
                .betType(BetTypeEntity.HOME_WIN)
                .potentialWinnings(190.0)
                .odds(1.9)
                .status(BetStatusEntity.PENDING)
                .placedAt(now)
                .totalGoalsValue(2.5)
                .overUnderSelection("OVER")
                .team("HOME")
                .build();

        // When
        Bet domain = BetEntityMapper.toDomain(entity);

        // Then
        assertThat(domain).isNotNull();
        assertThat(domain.getId()).isEqualTo(1L);
        assertThat(domain.getUserId()).isEqualTo(1L);
        assertThat(domain.getMatchId()).isEqualTo(2L);
        assertThat(domain.getAmount()).isEqualTo(100.0);
        assertThat(domain.getBetType()).isEqualTo(BetType.HOME_WIN);
        assertThat(domain.getPotentialWinnings()).isEqualTo(190.0);
        assertThat(domain.getOdds()).isEqualTo(1.9);
        assertThat(domain.getStatus()).isEqualTo(BetStatus.PENDING);
        assertThat(domain.getPlacedAt()).isEqualTo(now);
        assertThat(domain.getTotalGoalsValue()).isEqualTo(2.5);
        assertThat(domain.getOverUnderSelection()).isEqualTo("OVER");
        assertThat(domain.getTeam()).isEqualTo("HOME");
    }

    @Test
    void toEntity_shouldMapAllFields() {
        // Given
        UserEntity user = new UserEntity();
        user.setId(1L);
        
        MatchEntity match = new MatchEntity();
        match.setId(2L);
        
        LocalDateTime now = LocalDateTime.now();
        Bet domain = Bet.builder()
                .id(1L)
                .userId(1L)
                .matchId(2L)
                .amount(100.0)
                .betType(BetType.HOME_WIN)
                .potentialWinnings(190.0)
                .odds(1.9)
                .status(BetStatus.PENDING)
                .placedAt(now)
                .totalGoalsValue(2.5)
                .overUnderSelection("OVER")
                .team("HOME")
                .build();

        // When
        BetEntity entity = BetEntityMapper.toEntity(domain, user, match);

        // Then
        assertThat(entity).isNotNull();
        assertThat(entity.getId()).isEqualTo(1L);
        assertThat(entity.getUser()).isEqualTo(user);
        assertThat(entity.getMatch()).isEqualTo(match);
        assertThat(entity.getAmount()).isEqualTo(100.0);
        assertThat(entity.getBetType()).isEqualTo(BetTypeEntity.HOME_WIN);
        assertThat(entity.getPotentialWinnings()).isEqualTo(190.0);
        assertThat(entity.getOdds()).isEqualTo(1.9);
        assertThat(entity.getStatus()).isEqualTo(BetStatusEntity.PENDING);
        assertThat(entity.getPlacedAt()).isEqualTo(now);
        assertThat(entity.getTotalGoalsValue()).isEqualTo(2.5);
        assertThat(entity.getOverUnderSelection()).isEqualTo("OVER");
        assertThat(entity.getTeam()).isEqualTo("HOME");
    }

    @Test
    void toDomain_shouldMapBetTypeCorrectly() {
        // Test each bet type mapping
        for (BetTypeEntity entityType : BetTypeEntity.values()) {
            BetEntity entity = BetEntity.builder()
                    .amount(100.0)  // Required field
                    .betType(entityType)
                    .build();
            
            Bet domain = BetEntityMapper.toDomain(entity);
            assertThat(domain.getBetType().name()).isEqualTo(entityType.name());
        }
    }

    @Test
    void toEntity_shouldMapBetTypeCorrectly() {
        // Test each bet type mapping
        for (BetType domainType : BetType.values()) {
            Bet domain = Bet.builder()
                    .betType(domainType)
                    .build();
            
            BetEntity entity = BetEntityMapper.toEntity(domain, null, null);
            assertThat(entity.getBetType().name()).isEqualTo(domainType.name());
        }
    }

    @Test
    void toDomain_shouldMapStatusCorrectly() {
        // Test each status mapping
        for (BetStatusEntity entityStatus : BetStatusEntity.values()) {
            BetEntity entity = BetEntity.builder()
                    .amount(100.0)  // Required field
                    .status(entityStatus)
                    .build();
            
            Bet domain = BetEntityMapper.toDomain(entity);
            assertThat(domain.getStatus().name()).isEqualTo(entityStatus.name());
        }
    }

    @Test
    void toEntity_shouldMapStatusCorrectly() {
        // Test each status mapping
        for (BetStatus domainStatus : BetStatus.values()) {
            Bet domain = Bet.builder()
                    .status(domainStatus)
                    .build();
            
            BetEntity entity = BetEntityMapper.toEntity(domain, null, null);
            assertThat(entity.getStatus().name()).isEqualTo(domainStatus.name());
        }
    }
    
    @Test
    void toDomain_withNullBetType_shouldNotFail() {
        BetEntity entity = BetEntity.builder()
                .amount(100.0)  // Required field
                .betType(null)
                .build();
        
        Bet domain = BetEntityMapper.toDomain(entity);
        assertThat(domain.getBetType()).isNull();
    }
    
    @Test
    void toEntity_withNullBetType_shouldNotFail() {
        Bet domain = Bet.builder()
                .betType(null)
                .build();
        
        BetEntity entity = BetEntityMapper.toEntity(domain, null, null);
        assertThat(entity.getBetType()).isNull();
    }
    
    @Test
    void toDomain_withNullStatus_shouldNotFail() {
        BetEntity entity = BetEntity.builder()
                .amount(100.0)  // Required field
                .status(null)
                .build();
        
        Bet domain = BetEntityMapper.toDomain(entity);
        assertThat(domain.getStatus()).isNull();
    }
    
    @Test
    void toEntity_withNullStatus_shouldNotFail() {
        Bet domain = Bet.builder()
                .status(null)
                .build();
        
        BetEntity entity = BetEntityMapper.toEntity(domain, null, null);
        assertThat(entity.getStatus()).isNull();
    }
}

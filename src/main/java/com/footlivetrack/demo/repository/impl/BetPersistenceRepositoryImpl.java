package com.footlivetrack.demo.repository.impl;

import com.footlivetrack.demo.domain.Bet;
import com.footlivetrack.demo.entity.BetEntity;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.repository.interfaces.BetRepository;
import com.footlivetrack.demo.repository.interfaces.BetPersistenceRepository;
import com.footlivetrack.demo.repository.mapper.BetEntityMapper;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import com.footlivetrack.demo.repository.interfaces.MatchRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class BetPersistenceRepositoryImpl implements BetPersistenceRepository {

    private final BetRepository betRepository;
    private final UserRepository userRepository;
    private final MatchRepository matchRepository;

    @Override
    public Bet save(Bet bet) {
        UserEntity user = userRepository.findById(bet.getUserId())
                .orElseThrow(() -> new IllegalArgumentException("User not found with id: " + bet.getUserId()));
        MatchEntity match = matchRepository.findById(bet.getMatchId())
                .orElseThrow(() -> new IllegalArgumentException("Match not found with id: " + bet.getMatchId()));

        BetEntity entity = BetEntityMapper.toEntity(bet, user, match);
        BetEntity savedEntity = betRepository.save(entity);
        return BetEntityMapper.toDomain(savedEntity);
    }

    @Override
    public List<Bet> findAll() {
        return betRepository.findAll().stream()
                .map(BetEntityMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Bet> findById(Long id) {
        return betRepository.findById(id).map(BetEntityMapper::toDomain);
    }

    @Override
    public List<Bet> findByUserId(Long userId) {
        return betRepository.findByUserId(userId).stream()
                .map(BetEntityMapper::toDomain)
                .toList();
    }

    @Override
    public List<Bet> findByMatchId(Long matchId) {
        return betRepository.findByMatchId(matchId).stream()
                .map(BetEntityMapper::toDomain)
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        betRepository.deleteById(id);
    }
}

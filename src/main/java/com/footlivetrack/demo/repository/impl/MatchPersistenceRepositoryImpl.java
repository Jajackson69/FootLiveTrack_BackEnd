package com.footlivetrack.demo.repository.impl;

import com.footlivetrack.demo.domain.Match;
import com.footlivetrack.demo.entity.MatchEntity;
import com.footlivetrack.demo.repository.interfaces.MatchRepository;
import com.footlivetrack.demo.repository.interfaces.MatchPersistenceRepository;
import com.footlivetrack.demo.repository.mapper.MatchEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class MatchPersistenceRepositoryImpl implements MatchPersistenceRepository {

    private final MatchRepository matchRepository;

    @Override
    public Match save(Match match) {
        // Convert domain to entity
        MatchEntity entity = MatchEntityMapper.toEntity(match);
        // Save entity to DB and get the saved entity with ID
        MatchEntity savedEntity = matchRepository.save(entity);
        // Convert back to domain object with ID
        return MatchEntityMapper.toDomain(savedEntity);
    }

    @Override
    public List<Match> findAll() {
        return matchRepository.findAll().stream()
                .map(MatchEntityMapper::toDomain)  // Convert entities to domain objects
                .toList();
    }

    @Override
    public Optional<Match> findById(Long id) {
        return matchRepository.findById(id)
                .map(MatchEntityMapper::toDomain);  // Convert entity to domain object
    }

    @Override
    public List<Match> findByLiveTrue() {
        return matchRepository.findByLiveTrue().stream()
                .map(MatchEntityMapper::toDomain)  // Convert entities to domain objects
                .toList();
    }

    @Override
    public void deleteById(Long id) {
        matchRepository.deleteById(id);  // Delete by ID from DB
    }
}

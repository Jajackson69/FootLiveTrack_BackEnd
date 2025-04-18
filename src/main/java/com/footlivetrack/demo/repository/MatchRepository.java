package com.footlivetrack.demo.repository;

import com.footlivetrack.demo.entity.Match;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MatchRepository extends JpaRepository<Match, Long> {
    // Méthode personnalisée
    List<Match> findByIsLiveTrue();

    // Méthodes pour garder la compatibilité avec le service
    default void addMatch(Match match) {
        save(match);
    }

    default List<Match> getAllMatches() {
        return findAll();
    }

    default Optional<Match> getMatchById(long id) {
        return findById(id);
    }

    default List<Match> getLiveMatches() {
        return findByIsLiveTrue();
    }

    default boolean deleteMatch(long id) {
        if (existsById(id)) {
            deleteById(id);
            return true;
        }
        return false;
    }
}
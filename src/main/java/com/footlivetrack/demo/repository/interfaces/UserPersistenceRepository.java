package com.footlivetrack.demo.repository.interfaces;

import com.footlivetrack.demo.domain.User;

import java.util.Optional;

public interface UserPersistenceRepository {
    boolean existsByEmail(String email);
    void save(User user);
    Optional<User> findByVerificationToken(String token);
    Optional<User> findByEmail(String email);
    Optional<User> findById(Long id);
}
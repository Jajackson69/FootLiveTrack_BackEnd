package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import com.footlivetrack.demo.service.interfaces.BalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class BalanceServiceImpl implements BalanceService {
    private final UserPersistenceRepository userRepository;

    @Override
    public User addFunds(Long userId, double amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User updated = user.addFunds(amount);
        userRepository.save(updated);
        return updated;
    }

    @Override
    public User withdrawFunds(Long userId, double amount) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User updated = user.withdraw(amount);
        userRepository.save(updated);
        return updated;
    }

    @Override
    public double getBalance(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getBalance();
    }
}
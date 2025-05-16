package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import com.footlivetrack.demo.service.interfaces.BalanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.service.interfaces.PaymentMethodService;

import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BalanceServiceImpl implements BalanceService {

    private final UserPersistenceRepository userRepository;
    private final PaymentMethodService paymentMethodService;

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

    @Override
    public Optional<User> depositWithPaymentMethod(Long userId, Long paymentMethodId, double amount) {
        Optional<PaymentMethod> paymentMethodOpt = paymentMethodService.findById(paymentMethodId);
        if (paymentMethodOpt.isEmpty()) return Optional.empty();

        PaymentMethod paymentMethod = paymentMethodOpt.get();

        if (!paymentMethod.getUserId().equals(userId)) return Optional.empty();

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User not found"));

        User updated = user.addFunds(amount);
        userRepository.save(updated);
        return Optional.of(updated);
    }
}

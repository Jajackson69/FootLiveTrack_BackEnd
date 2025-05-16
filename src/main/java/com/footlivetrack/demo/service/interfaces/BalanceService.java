package com.footlivetrack.demo.service.interfaces;

import com.footlivetrack.demo.domain.User;

import java.util.Optional;

public interface BalanceService {
    User addFunds(Long userId, double amount);
    User withdrawFunds(Long userId, double amount);
    double getBalance(Long userId);
    Optional<User> depositWithPaymentMethod(Long userId, Long paymentMethodId, double amount);
}
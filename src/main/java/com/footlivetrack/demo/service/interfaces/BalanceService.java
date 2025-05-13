package com.footlivetrack.demo.service.interfaces;

import com.footlivetrack.demo.domain.User;

public interface BalanceService {
    User addFunds(Long userId, double amount);
    User withdrawFunds(Long userId, double amount);
    double getBalance(Long userId);
}
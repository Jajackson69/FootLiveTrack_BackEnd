package com.footlivetrack.demo.validation;

import com.footlivetrack.demo.exception.ValidationException;
import org.springframework.stereotype.Component;

@Component
public class BalanceValidator {

    public void validateDepositAmount(double amount) {
        if (amount <= 0) {
            throw new ValidationException("Deposit amount must be greater than zero");
        }
        
        if (amount > 10000) {
            throw new ValidationException("Maximum deposit amount is 10,000");
        }
    }
    
    public void validateWithdrawalAmount(double amount, double currentBalance) {
        if (amount <= 0) {
            throw new ValidationException("Withdrawal amount must be greater than zero");
        }
        
        if (amount > currentBalance) {
            throw new ValidationException("Insufficient funds. Your current balance is " + currentBalance);
        }
    }
    
    public void validateBetAmount(double amount, double currentBalance) {
        if (amount <= 0) {
            throw new ValidationException("Bet amount must be greater than zero");
        }
        
        if (amount > currentBalance) {
            throw new ValidationException("Insufficient funds for this bet. Your current balance is " + currentBalance);
        }
    }
}

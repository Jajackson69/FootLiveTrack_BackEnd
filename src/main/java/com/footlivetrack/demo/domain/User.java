package com.footlivetrack.demo.domain;

import lombok.Builder;
import lombok.Getter;
import lombok.With;
import java.util.Date;

@Getter
@Builder(toBuilder = true)
public class User {
    private final Long id;
    private final String firstName;
    private final String lastName;
    private final String email;
    @With
    private final boolean verified;
    @With private final String verificationToken;
    private final String resetToken;
    private final String password;
    private final double balance;
    private final Date registrationDate;
    private final Role role;

    public User verify() {
        if (verified) throw new IllegalStateException("Already verified");
        return this.toBuilder()
                .verified(true)
                .verificationToken(null)
                .build();
    }

    public boolean canLogin() {
        return verified;
    }

    public User addFunds(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        return this.toBuilder()
                .balance(this.balance + amount)
                .build();
    }

    public User withdraw(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be positive");
        }
        if (amount > this.balance) {
            throw new IllegalArgumentException("Insufficient funds");
        }
        return this.toBuilder()
                .balance(this.balance - amount)
                .build();
    }
}


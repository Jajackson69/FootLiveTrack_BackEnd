package com.footlivetrack.demo.dto;

public record BalanceResponseDTO(double balance, String message) {

    // Constructor to handle both success (balance) and error (message) cases
    public BalanceResponseDTO(double balance) {
        this(balance, null); // No message in success case
    }

    public BalanceResponseDTO(String message) {
        this(0.0, message); // Default balance is 0.0
    }
}

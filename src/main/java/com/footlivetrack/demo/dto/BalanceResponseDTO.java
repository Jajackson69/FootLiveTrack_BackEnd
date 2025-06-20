package com.footlivetrack.demo.dto;

public record BalanceResponseDTO(String balance, String message) {

    // Constructor to handle both success (balance) and error (message) cases
    public BalanceResponseDTO(double balance) {
        this(String.format("%.2f", balance), null); // Always 2 decimals
    }

    public BalanceResponseDTO(String message) {
        this("0.00", message); // Default balance is 0.00
    }
}

package com.footlivetrack.demo.domain;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class PaymentMethod {

    private Long id;
    private Long userId;
    private String cardNumber;
    private String cardholderName;
    private String cardType;  // e.g., "Visa", "MasterCard"
    private String expiryDate;  // Format MM/YY
    private String billingAddress;

    public boolean isCardNumberValid() {
        return cardNumber != null && cardNumber.length() == 16;  // Placeholder for validation
    }

    public boolean isExpired() {
        return false;
    }

    // Business logic to format the card number (just an example)
    public String getFormattedCardNumber() {
        return cardNumber.substring(0, 4) + " **** **** " + cardNumber.substring(12);
    }
}

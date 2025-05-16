package com.footlivetrack.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentMethodRequestDTO {
    private Long userId;
    private String cardNumber;
    private String cardholderName;
    private String cardType;  // e.g., "Visa", "MasterCard"
    private String expiryDate;  // Format MM/YY
    private String billingAddress;
}

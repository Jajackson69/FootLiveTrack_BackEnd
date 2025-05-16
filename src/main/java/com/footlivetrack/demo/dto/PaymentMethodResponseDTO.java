package com.footlivetrack.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class PaymentMethodResponseDTO {
    private Long id;
    private Long userId;
    private String cardNumber;
    private String cardholderName;
    private String cardType;
    private String expiryDate;
    private String billingAddress;
}

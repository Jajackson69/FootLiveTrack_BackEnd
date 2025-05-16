package com.footlivetrack.demo.dto;

import lombok.Data;

@Data
public class DepositRequestDTO {
    private Long userId;
    private Long paymentMethodId;
    private Double amount;
}

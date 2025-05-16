package com.footlivetrack.demo.repository.mapper;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.entity.PaymentMethodEntity;

public class PaymentMethodMapper {

    // Convert PaymentMethod to PaymentMethodEntity
    public static PaymentMethodEntity toEntity(PaymentMethod paymentMethod) {
        return PaymentMethodEntity.builder()
                .userId(paymentMethod.getUserId())
                .cardNumber(paymentMethod.getCardNumber())
                .cardholderName(paymentMethod.getCardholderName())
                .cardType(paymentMethod.getCardType())
                .expiryDate(paymentMethod.getExpiryDate())
                .billingAddress(paymentMethod.getBillingAddress())
                .build();
    }

    // Convert PaymentMethodEntity to PaymentMethod
    public static PaymentMethod toDomain(PaymentMethodEntity entity) {
        return new PaymentMethod(
                entity.getId(),
                entity.getUserId(),
                entity.getCardNumber(),
                entity.getCardholderName(),
                entity.getCardType(),
                entity.getExpiryDate(),
                entity.getBillingAddress()
        );
    }
}

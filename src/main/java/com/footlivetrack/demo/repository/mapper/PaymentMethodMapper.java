package com.footlivetrack.demo.repository.mapper;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.entity.PaymentMethodEntity;

public class PaymentMethodMapper {

    public static PaymentMethodEntity toEntity(PaymentMethod paymentMethod) {
        return PaymentMethodEntity.builder()
                .id(paymentMethod.getId())
                .userId(paymentMethod.getUserId())
                .cardNumber(paymentMethod.getCardNumber())
                .cardholderName(paymentMethod.getCardholderName())
                .cardType(paymentMethod.getCardType())
                .expiryDate(paymentMethod.getExpiryDate())
                .billingAddress(paymentMethod.getBillingAddress())
                .build();
    }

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

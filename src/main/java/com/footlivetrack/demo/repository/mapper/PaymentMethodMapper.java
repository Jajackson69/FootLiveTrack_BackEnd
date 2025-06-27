package com.footlivetrack.demo.repository.mapper;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.entity.PaymentMethodEntity;

public class PaymentMethodMapper {

    public static PaymentMethodEntity toEntity(PaymentMethod paymentMethod) {
        if (paymentMethod == null) {
            return null;
        }
        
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
        if (entity == null) {
            return null;
        }
        
        PaymentMethod paymentMethod = new PaymentMethod();
        paymentMethod.setId(entity.getId());
        paymentMethod.setUserId(entity.getUserId());
        paymentMethod.setCardNumber(entity.getCardNumber());
        paymentMethod.setCardholderName(entity.getCardholderName());
        paymentMethod.setCardType(entity.getCardType());
        paymentMethod.setExpiryDate(entity.getExpiryDate());
        paymentMethod.setBillingAddress(entity.getBillingAddress());
        return paymentMethod;
    }
}

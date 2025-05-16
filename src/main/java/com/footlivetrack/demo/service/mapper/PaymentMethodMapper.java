package com.footlivetrack.demo.service.mapper;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.dto.PaymentMethodRequestDTO;
import com.footlivetrack.demo.dto.PaymentMethodResponseDTO;
import com.footlivetrack.demo.entity.PaymentMethodEntity;

public class PaymentMethodMapper {

    public static PaymentMethod toDomain(PaymentMethodEntity entity) {
        if (entity == null) return null;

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

    public static PaymentMethodEntity toEntity(PaymentMethod domain) {
        if (domain == null) return null;

        return PaymentMethodEntity.builder()
                .id(domain.getId())
                .userId(domain.getUserId())
                .cardNumber(domain.getCardNumber())
                .cardholderName(domain.getCardholderName())
                .cardType(domain.getCardType())
                .expiryDate(domain.getExpiryDate())
                .billingAddress(domain.getBillingAddress())
                .build();
    }

    public static PaymentMethod toDomain(PaymentMethodRequestDTO dto) {
        if (dto == null) return null;

        return new PaymentMethod(
                null,
                dto.getUserId(),
                dto.getCardNumber(),
                dto.getCardholderName(),
                dto.getCardType(),
                dto.getExpiryDate(),
                dto.getBillingAddress()
        );
    }

    public static PaymentMethodResponseDTO toResponseDTO(PaymentMethod domain) {
        if (domain == null) return null;

        return new PaymentMethodResponseDTO(
                domain.getId(),
                domain.getUserId(),
                domain.getCardNumber(),
                domain.getCardholderName(),
                domain.getCardType(),
                domain.getExpiryDate(),
                domain.getBillingAddress()
        );
    }
}

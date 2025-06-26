package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.exception.ResourceNotFoundException;
import com.footlivetrack.demo.repository.interfaces.PaymentMethodPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import com.footlivetrack.demo.service.interfaces.PaymentMethodService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentMethodServiceImpl implements PaymentMethodService {

    private final PaymentMethodPersistenceRepository paymentMethodPersistenceRepository;
    private final UserRepository userRepository;

    @Override
    public void save(PaymentMethod paymentMethod) {
        if (paymentMethod == null || paymentMethod.getUserId() == null) {
            throw new IllegalArgumentException("Payment method and user ID must not be null");
        }
        if (!userExists(paymentMethod.getUserId())) {
            throw new ResourceNotFoundException("User", "id", paymentMethod.getUserId());
        }
        paymentMethodPersistenceRepository.save(paymentMethod);
    }

    @Override
    public List<PaymentMethod> findByUserId(Long userId) {
        if (!userExists(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }
        return paymentMethodPersistenceRepository.findByUserId(userId);
    }

    @Override
    public Optional<PaymentMethod> findById(Long id) {
        return paymentMethodPersistenceRepository.findById(id);
    }

    @Override
    public boolean userExists(Long userId) {
        return userRepository.existsById(userId);
    }

    // === NOUVEAU : mise à jour ===
    @Override
    @Transactional
    public PaymentMethod update(Long id, PaymentMethod paymentMethod) {
        // 1. Récupère l’entité existante ou lève ResourceNotFoundException
        PaymentMethod existing = paymentMethodPersistenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PaymentMethod", "id", id));

        // 2. Met à jour les champs modifiables
        existing.setCardNumber(paymentMethod.getCardNumber());
        existing.setCardholderName(paymentMethod.getCardholderName());
        existing.setCardType(paymentMethod.getCardType());
        existing.setExpiryDate(paymentMethod.getExpiryDate());
        existing.setBillingAddress(paymentMethod.getBillingAddress());
        return paymentMethodPersistenceRepository.update(existing);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        paymentMethodPersistenceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PaymentMethod", "id", id));

        paymentMethodPersistenceRepository.deleteById(id);
    }
}

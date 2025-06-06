package com.footlivetrack.demo.repository.interfaces;

import com.footlivetrack.demo.domain.PaymentMethod;
import java.util.List;
import java.util.Optional;

public interface PaymentMethodPersistenceRepository {
    void save(PaymentMethod paymentMethod);
    List<PaymentMethod> findByUserId(Long userId);
    Optional<PaymentMethod> findById(Long id);
    PaymentMethod update(PaymentMethod paymentMethod);
    void deleteById(Long id);
}

package com.footlivetrack.demo.service.interfaces;

import com.footlivetrack.demo.domain.PaymentMethod;
import java.util.List;
import java.util.Optional;

public interface PaymentMethodService {
    void save(PaymentMethod paymentMethod);
    List<PaymentMethod> findByUserId(Long userId);
    Optional<PaymentMethod> findById(Long id);
    boolean userExists(Long userId);
    PaymentMethod update(Long id, PaymentMethod paymentMethod);
    void deleteById(Long id);

}

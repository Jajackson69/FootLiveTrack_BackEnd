package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.exception.ResourceNotFoundException;
import com.footlivetrack.demo.repository.interfaces.PaymentMethodPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import com.footlivetrack.demo.service.interfaces.PaymentMethodService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PaymentMethodServiceImpl implements PaymentMethodService {

    private final PaymentMethodPersistenceRepository paymentMethodPersistenceRepository;
    private final UserRepository userRepository;

    @Override
    public void save(PaymentMethod paymentMethod) {
        paymentMethodPersistenceRepository.save(paymentMethod);
    }

    @Override
    public List<PaymentMethod> findByUserId(Long userId) {
        // Check if user exists first
        if (!userExists(userId)) {
            throw new ResourceNotFoundException("User", "id", userId);
        }
        
        // Get payment methods
        List<PaymentMethod> methods = paymentMethodPersistenceRepository.findByUserId(userId);
        
        // If no payment methods found, still return an empty list
        return methods;
    }

    @Override
    public Optional<PaymentMethod> findById(Long id) {
        return paymentMethodPersistenceRepository.findById(id);
    }
    
    @Override
    public boolean userExists(Long userId) {
        return userRepository.existsById(userId);
    }
}

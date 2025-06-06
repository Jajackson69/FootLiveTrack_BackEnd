package com.footlivetrack.demo.repository.impl;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.entity.PaymentMethodEntity;
import com.footlivetrack.demo.repository.interfaces.PaymentMethodPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.PaymentMethodRepository;
import com.footlivetrack.demo.repository.mapper.PaymentMethodMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
@RequiredArgsConstructor
public class PaymentMethodPersistenceRepositoryImpl implements PaymentMethodPersistenceRepository {

    private final PaymentMethodRepository paymentMethodRepository;

    @Override
    public void save(PaymentMethod paymentMethod) {
        PaymentMethodEntity entity = PaymentMethodMapper.toEntity(paymentMethod);
        paymentMethodRepository.save(entity);
    }

    @Override
    public List<PaymentMethod> findByUserId(Long userId) {
        List<PaymentMethodEntity> entities = paymentMethodRepository.findByUserId(userId);
        return entities.stream()
                .map(PaymentMethodMapper::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<PaymentMethod> findById(Long id) {
        return paymentMethodRepository.findById(id)
                .map(PaymentMethodMapper::toDomain);
    }

    @Override
    public PaymentMethod update(PaymentMethod paymentMethod) {
        PaymentMethodEntity entity = PaymentMethodMapper.toEntity(paymentMethod);
        PaymentMethodEntity updatedEntity = paymentMethodRepository.save(entity);
        return PaymentMethodMapper.toDomain(updatedEntity);
    }

    @Override
    public void deleteById(Long id) {
        paymentMethodRepository.deleteById(id);
    }
}

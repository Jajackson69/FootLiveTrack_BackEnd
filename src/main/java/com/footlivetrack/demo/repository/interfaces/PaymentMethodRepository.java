package com.footlivetrack.demo.repository.interfaces;

import com.footlivetrack.demo.entity.PaymentMethodEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethodEntity, Long> {
    List<PaymentMethodEntity> findByUserId(Long userId);
}

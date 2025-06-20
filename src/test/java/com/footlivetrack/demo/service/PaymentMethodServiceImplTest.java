package com.footlivetrack.demo.service;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.repository.interfaces.PaymentMethodPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import com.footlivetrack.demo.service.impl.PaymentMethodServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.util.Collections;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class PaymentMethodServiceImplTest {
    private PaymentMethodPersistenceRepository paymentRepo;
    private UserRepository userRepo;
    private PaymentMethodServiceImpl service;

    @BeforeEach
    void setUp() {
        paymentRepo = mock(PaymentMethodPersistenceRepository.class);
        userRepo = mock(UserRepository.class);
        service = new PaymentMethodServiceImpl(paymentRepo, userRepo);
        UserEntity userEntity = UserEntity.builder().id(1L).build();
        when(userRepo.findById(1L)).thenReturn(Optional.of(userEntity));
    }

    @Test
    void findByUserIdReturnsList() {
        when(paymentRepo.findByUserId(1L)).thenReturn(Collections.emptyList());
        assertNotNull(service.findByUserId(1L));
    }
}
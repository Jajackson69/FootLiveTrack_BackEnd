package com.footlivetrack.demo.service;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.exception.ResourceNotFoundException;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.repository.interfaces.PaymentMethodPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import com.footlivetrack.demo.service.impl.PaymentMethodServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentMethodServiceImplTest {
    @Mock
    private PaymentMethodPersistenceRepository paymentRepo;
    
    @Mock
    private UserRepository userRepo;
    
    @InjectMocks
    private PaymentMethodServiceImpl service;

    @Test
    void findByUserId_WhenUserExists_ReturnsPaymentMethods() {
        // Arrange
        Long userId = 1L;
        when(userRepo.existsById(userId)).thenReturn(true);
        when(paymentRepo.findByUserId(userId)).thenReturn(Collections.emptyList());

        // Act
        List<PaymentMethod> result = service.findByUserId(userId);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userRepo).existsById(userId);
        verify(paymentRepo).findByUserId(userId);
    }

    @Test
    void findByUserId_WhenUserDoesNotExist_ThrowsException() {
        // Arrange
        Long userId = 99L;
        when(userRepo.existsById(userId)).thenReturn(false);

        // Act & Assert
        assertThrows(ResourceNotFoundException.class, () -> service.findByUserId(userId));
        verify(userRepo).existsById(userId);
        verify(paymentRepo, never()).findByUserId(anyLong());
    }
}
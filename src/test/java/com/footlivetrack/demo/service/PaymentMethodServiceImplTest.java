package com.footlivetrack.demo.service;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.exception.ResourceNotFoundException;
import com.footlivetrack.demo.repository.interfaces.PaymentMethodPersistenceRepository;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import com.footlivetrack.demo.service.impl.PaymentMethodServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.api.function.Executable;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PaymentMethodServiceImplTest {
    private static final Long USER_ID = 1L;
    private static final Long PAYMENT_METHOD_ID = 100L;
    
    @Mock
    private PaymentMethodPersistenceRepository paymentRepo;
    
    @Mock
    private UserRepository userRepo;
    
    @InjectMocks
    private PaymentMethodServiceImpl service;

    @Test
    void save_ShouldSavePaymentMethod() {
        // Arrange
        PaymentMethod paymentMethod = new PaymentMethod();
        paymentMethod.setUserId(USER_ID);
        
        when(userRepo.existsById(USER_ID)).thenReturn(true);
        
        // Act
        service.save(paymentMethod);
        
        // Assert
        verify(userRepo).existsById(USER_ID);
        verify(paymentRepo).save(paymentMethod);
    }
    
    @Test
    void save_WhenUserDoesNotExist_ShouldThrowException() {
        // Arrange
        PaymentMethod paymentMethod = new PaymentMethod();
        paymentMethod.setUserId(USER_ID);
        
        when(userRepo.existsById(USER_ID)).thenReturn(false);
        
        // Act
        Executable action = () -> service.save(paymentMethod);
        
        // Assert
        assertThrows(ResourceNotFoundException.class, action);
        verify(userRepo).existsById(USER_ID);
        verify(paymentRepo, never()).save(any());
    }
    
    @Test
    void save_WhenPaymentMethodIsNull_ShouldThrowException() {
        // Act
        Executable action = () -> service.save(null);
        
        // Assert
        assertThrows(IllegalArgumentException.class, action);
        verifyNoInteractions(paymentRepo);
    }
    
    @Test
    void save_WhenUserIdIsNull_ShouldThrowException() {
        // Arrange
        PaymentMethod paymentMethod = new PaymentMethod();
        paymentMethod.setUserId(null);
        
        // Act
        Executable action = () -> service.save(paymentMethod);
        
        // Assert
        assertThrows(IllegalArgumentException.class, action);
        verifyNoInteractions(paymentRepo);
    }

    @Test
    void findByUserId_WhenUserExists_ReturnsPaymentMethods() {
        // Arrange
        when(userRepo.existsById(USER_ID)).thenReturn(true);
        when(paymentRepo.findByUserId(USER_ID)).thenReturn(Collections.emptyList());

        // Act
        List<PaymentMethod> result = service.findByUserId(USER_ID);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(userRepo).existsById(USER_ID);
        verify(paymentRepo).findByUserId(USER_ID);
    }

    @Test
    void findByUserId_WhenUserDoesNotExist_ThrowsException() {
        // Arrange
        when(userRepo.existsById(USER_ID)).thenReturn(false);

        // Act
        Executable action = () -> service.findByUserId(USER_ID);
        
        // Assert
        assertThrows(ResourceNotFoundException.class, action);
        verify(userRepo).existsById(USER_ID);
        verify(paymentRepo, never()).findByUserId(anyLong());
    }
    
    @Test
    void findById_WhenExists_ReturnsPaymentMethod() {
        // Arrange
        PaymentMethod expected = new PaymentMethod();
        when(paymentRepo.findById(PAYMENT_METHOD_ID)).thenReturn(Optional.of(expected));
        
        // Act
        Optional<PaymentMethod> result = service.findById(PAYMENT_METHOD_ID);
        
        // Assert
        assertTrue(result.isPresent());
        assertEquals(expected, result.get());
        verify(paymentRepo).findById(PAYMENT_METHOD_ID);
    }
    
    @Test
    void findById_WhenNotExists_ReturnsEmpty() {
        // Arrange
        when(paymentRepo.findById(PAYMENT_METHOD_ID)).thenReturn(Optional.empty());
        
        // Act
        Optional<PaymentMethod> result = service.findById(PAYMENT_METHOD_ID);
        
        // Assert
        assertTrue(result.isEmpty());
        verify(paymentRepo).findById(PAYMENT_METHOD_ID);
    }
    
    @Test
    void update_WhenExists_UpdatesAndReturnsPaymentMethod() {
        // Arrange
        PaymentMethod existing = new PaymentMethod();
        existing.setId(PAYMENT_METHOD_ID);
        existing.setCardNumber("1111222233334444");
        
        PaymentMethod updateData = new PaymentMethod();
        updateData.setCardNumber("5555666677778888");
        updateData.setCardholderName("New Name");
        
        when(paymentRepo.findById(PAYMENT_METHOD_ID)).thenReturn(Optional.of(existing));
        when(paymentRepo.update(any())).thenAnswer(invocation -> invocation.getArgument(0));
        
        // Act
        PaymentMethod result = service.update(PAYMENT_METHOD_ID, updateData);
        
        // Assert
        assertNotNull(result);
        assertEquals(PAYMENT_METHOD_ID, result.getId());
        assertEquals("5555666677778888", result.getCardNumber());
        assertEquals("New Name", result.getCardholderName());
        verify(paymentRepo).update(any(PaymentMethod.class));
    }
    
    @Test
    void update_WhenNotExists_ThrowsException() {
        // Arrange
        when(paymentRepo.findById(PAYMENT_METHOD_ID)).thenReturn(Optional.empty());
        
        // Act
        Executable action = () -> service.update(PAYMENT_METHOD_ID, new PaymentMethod());
        
        // Assert
        assertThrows(ResourceNotFoundException.class, action);
        verify(paymentRepo, never()).update(any());
    }
    
    @Test
    void deleteById_WhenExists_DeletesPaymentMethod() {
        // Arrange
        PaymentMethod existing = new PaymentMethod();
        when(paymentRepo.findById(PAYMENT_METHOD_ID)).thenReturn(Optional.of(existing));
        
        // Act
        service.deleteById(PAYMENT_METHOD_ID);
        
        // Assert
        verify(paymentRepo).deleteById(PAYMENT_METHOD_ID);
    }
    
    @Test
    void deleteById_WhenNotExists_ThrowsException() {
        // Arrange
        when(paymentRepo.findById(PAYMENT_METHOD_ID)).thenReturn(Optional.empty());
        
        // Act
        Executable action = () -> service.deleteById(PAYMENT_METHOD_ID);
        
        // Assert
        assertThrows(ResourceNotFoundException.class, action);
        verify(paymentRepo, never()).deleteById(anyLong());
    }
    
    @Test
    void userExists_ShouldDelegateToUserRepository() {
        // Arrange
        when(userRepo.existsById(USER_ID)).thenReturn(true);
        
        // Act
        boolean exists = service.userExists(USER_ID);
        
        // Assert
        assertTrue(exists);
        verify(userRepo).existsById(USER_ID);
    }
}
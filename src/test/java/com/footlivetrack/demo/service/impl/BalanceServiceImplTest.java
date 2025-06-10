package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.PaymentMethod;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import com.footlivetrack.demo.service.interfaces.PaymentMethodService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class BalanceServiceImplTest {

    private UserPersistenceRepository userRepo;
    private PaymentMethodService paymentService;
    private BalanceServiceImpl service;

    @BeforeEach
    void setUp() {
        userRepo = mock(UserPersistenceRepository.class);
        paymentService = mock(PaymentMethodService.class);
        service = new BalanceServiceImpl(userRepo, paymentService);
    }

    private User createTestUser(Long id, double balance) {
        return User.builder()
                .id(id)
                .names(List.of("Test", "User"))
                .email("test@example.com")
                .balance(balance)
                .verified(true)
                .verificationToken(null)
                .build();
    }

    @Test
    void addFunds_shouldAddAmountAndSave() {
        User user = createTestUser(1L, 10.0);
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        doNothing().when(userRepo).save(any(User.class));
        User result = service.addFunds(1L, 5);
        assertThat(result.getBalance()).isEqualTo(15.0);
        verify(userRepo).save(any(User.class));
    }

    @Test
    void addFunds_shouldThrowWhenUserNotFound() {
        when(userRepo.findById(1L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.addFunds(1L, 5))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");
        verify(userRepo, never()).save(any(User.class));
    }

    @Test
    void withdrawFunds_shouldSubtractAmountAndSave() {
        User user = createTestUser(2L, 20.0);
        when(userRepo.findById(2L)).thenReturn(Optional.of(user));
        doNothing().when(userRepo).save(any(User.class));
        User result = service.withdrawFunds(2L, 8);
        assertThat(result.getBalance()).isEqualTo(12.0);
        verify(userRepo).save(any(User.class));
    }

    @Test
    void withdrawFunds_shouldThrowWhenInsufficientBalance() {
        User user = createTestUser(3L, 5.0);
        when(userRepo.findById(3L)).thenReturn(Optional.of(user));
        assertThatThrownBy(() -> service.withdrawFunds(3L, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessage("Insufficient funds");
        verify(userRepo, never()).save(any(User.class));
    }

    @Test
    void getBalance_shouldReturnUserBalance() {
        User user = createTestUser(4L, 42.0);
        when(userRepo.findById(4L)).thenReturn(Optional.of(user));
        double balance = service.getBalance(4L);
        assertThat(balance).isEqualTo(42.0);
    }

    @Test
    void getBalance_shouldThrowWhenUserNotFound() {
        when(userRepo.findById(4L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> service.getBalance(4L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");
        verify(userRepo, never()).save(any(User.class));
    }

    @Test
    void depositWithPaymentMethod_shouldReturnUpdatedUser() {
        User user = createTestUser(5L, 20.0);
        PaymentMethod method = new PaymentMethod();
        method.setId(100L);
        method.setUserId(5L);
        when(paymentService.findById(100L)).thenReturn(Optional.of(method));
        when(userRepo.findById(5L)).thenReturn(Optional.of(user));
        doNothing().when(userRepo).save(any(User.class));
        Optional<User> result = service.depositWithPaymentMethod(5L, 100L, 30);
        assertThat(result).isPresent();
        assertThat(result.get().getBalance()).isEqualTo(50.0);
        verify(userRepo).save(any(User.class));
    }

    @Test
    void depositWithPaymentMethod_shouldReturnEmptyWhenMethodNotFound() {
        when(paymentService.findById(999L)).thenReturn(Optional.empty());
        Optional<User> result = service.depositWithPaymentMethod(5L, 999L, 30);
        assertThat(result).isEmpty();
        verify(userRepo, never()).save(any());
    }

    @Test
    void depositWithPaymentMethod_shouldReturnEmptyWhenUserMismatch() {
        PaymentMethod method = new PaymentMethod();
        method.setId(101L);
        method.setUserId(999L);
        when(paymentService.findById(101L)).thenReturn(Optional.of(method));
        Optional<User> result = service.depositWithPaymentMethod(5L, 101L, 30);
        assertThat(result).isEmpty();
        verify(userRepo, never()).save(any());
    }

    @Test
    void depositWithPaymentMethod_shouldThrowWhenUserNotFound() {
        PaymentMethod method = new PaymentMethod();
        method.setId(101L);
        method.setUserId(5L);
        when(paymentService.findById(101L)).thenReturn(Optional.of(method));
        when(userRepo.findById(5L)).thenReturn(Optional.empty());
        
        assertThatThrownBy(() -> service.depositWithPaymentMethod(5L, 101L, 30))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("User not found");
                
        verify(userRepo, never()).save(any());
    }
}

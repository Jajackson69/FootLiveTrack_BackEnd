package com.footlivetrack.demo.service;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.repository.interfaces.UserPersistenceRepository;
import com.footlivetrack.demo.service.impl.BalanceServiceImpl;
import com.footlivetrack.demo.service.interfaces.PaymentMethodService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import java.util.Optional;

public class BalanceServiceImplTest {
    private UserPersistenceRepository userRepo;
    private PaymentMethodService paymentMethodService;
    private BalanceServiceImpl service;

    @BeforeEach
    void setUp() {
        userRepo = mock(UserPersistenceRepository.class);
        paymentMethodService = mock(PaymentMethodService.class);
        service = new BalanceServiceImpl(userRepo, paymentMethodService);
    }

    @Test
    void addFundsReturnsUser() {
        User user = User.builder().id(1L).balance(100.0).build();
        when(userRepo.findById(1L)).thenReturn(Optional.of(user));
        doNothing().when(userRepo).save(any());
        User res = service.addFunds(1L, 50.0);
        assertNotNull(res);
        assertEquals(150.0, res.getBalance());
    }
}
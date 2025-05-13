package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

class BalanceServiceTest {
    private BalanceService service;
    private UserRepository userRepo;

    @BeforeEach
    void setUp() {
        userRepo = mock(UserRepository.class);
        service = new BalanceService(userRepo);
    }


    @Test
    void addFunds_updatesBalance_and_saves() {
        UserEntity u = new UserEntity(); u.setId(1L); u.setBalance(10);
        when(userRepo.findById(1L)).thenReturn(Optional.of(u));

        service.addFunds(1L, 5);
        assertThat(u.getBalance()).isEqualTo(15);
        verify(userRepo).save(u);
    }

    @Test
    void withdrawFunds_success_updatesBalance() {
        UserEntity u = new UserEntity(); u.setId(2L); u.setBalance(20);
        when(userRepo.findById(2L)).thenReturn(Optional.of(u));

        service.withdrawFunds(2L, 7);
        assertThat(u.getBalance()).isEqualTo(13);
    }

    @Test
    void withdrawFunds_insufficient_throws() {
        UserEntity u = new UserEntity(); u.setId(3L); u.setBalance(5);
        when(userRepo.findById(3L)).thenReturn(Optional.of(u));
        assertThrows(RuntimeException.class, () -> service.withdrawFunds(3L, 10));
    }

    @Test
    void getBalance_returnsCurrentBalance() {
        UserEntity u = new UserEntity(); u.setId(4L); u.setBalance(42);
        when(userRepo.findById(4L)).thenReturn(Optional.of(u));
        double bal = service.getBalance(4L);
        assertThat(bal).isEqualTo(42);
    }
}

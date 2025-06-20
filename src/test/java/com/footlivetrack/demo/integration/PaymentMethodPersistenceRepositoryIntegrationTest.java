package com.footlivetrack.demo.integration;

import com.footlivetrack.demo.repository.interfaces.PaymentMethodPersistenceRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.Assertions.assertThat;
import org.springframework.test.context.ActiveProfiles;

@SpringBootTest
@ActiveProfiles("test")
public class PaymentMethodPersistenceRepositoryIntegrationTest {
    @Autowired
    PaymentMethodPersistenceRepository paymentRepo;

    @Test
    void testFindByUserId() {
        assertThat(paymentRepo.findByUserId(1L)).isNotNull();
    }
} 
package com.footlivetrack.demo.service;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.service.impl.MailServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSender;
import jakarta.mail.internet.MimeMessage;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class MailServiceImplTest {
    private MailServiceImpl service;
    private JavaMailSender mailSender;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        service = new MailServiceImpl(mailSender);
    }

    @Test
    void sendVerificationEmailDoesNotThrow() {
        User user = User.builder().id(1L).email("test@example.com").build();
        assertDoesNotThrow(() -> service.sendVerificationEmail(user));
    }
}
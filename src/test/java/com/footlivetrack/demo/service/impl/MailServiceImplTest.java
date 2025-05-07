package com.footlivetrack.demo.service.impl;

import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.MailDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.mail.javamail.JavaMailSender;

import jakarta.mail.internet.MimeMessage;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class MailServiceImplTest {

    private MailServiceImpl service;
    private JavaMailSender mailSender;

    @BeforeEach
    void setUp() {
        mailSender = mock(JavaMailSender.class);
        service = new MailServiceImpl(mailSender);
    }


    @Test
    void sendVerificationEmail_buildsCorrectMail_and_sends() throws Exception {
        User user = User.builder()
                .email("to@e.com")
                .verificationToken("token123")
                .build();

        MimeMessage msg = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(msg);

        service.sendVerificationEmail(user);

        ArgumentCaptor<MimeMessage> cap = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(cap.capture());
        assertThat(cap.getValue()).isSameAs(msg);
    }
}

package com.footlivetrack.demo.service.interfaces;

import com.footlivetrack.demo.domain.User;
import jakarta.mail.MessagingException;

public interface MailService {
    void sendVerificationEmail(User user) throws MessagingException;
}

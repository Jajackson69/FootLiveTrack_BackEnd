package com.footlivetrack.demo.service.interfaces;

import com.footlivetrack.demo.domain.User;
import jakarta.mail.MessagingException;

public interface AuthenticationService {
    User registerUser(User user) throws MessagingException;
    void verifyUser(String token);
    String login(String email, String password);
}

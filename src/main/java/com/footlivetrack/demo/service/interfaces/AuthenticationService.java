package com.footlivetrack.demo.service.interfaces;

import com.footlivetrack.demo.dto.LoginDTO;
import com.footlivetrack.demo.dto.TokenResponseDTO;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.dto.UserResponseDTO;
import jakarta.mail.MessagingException;

public interface AuthenticationService {
    User registerUser(User user) throws MessagingException;
    void verifyUser(String token);
    String login(String email, String password);
}

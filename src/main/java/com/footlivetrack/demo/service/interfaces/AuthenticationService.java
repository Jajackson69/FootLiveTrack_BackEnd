package com.footlivetrack.demo.service.interfaces;

import com.footlivetrack.demo.dto.UserDTO;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;

@Service
public interface AuthenticationService {

    void registerUser(String firstName, String lastName, String email, String password) throws MessagingException;

    void verifyUser(String token);

    String login(String email, String password);
}

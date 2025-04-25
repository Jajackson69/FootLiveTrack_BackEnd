package com.footlivetrack.demo.service.interfaces;

import com.footlivetrack.demo.dto.LoginDTO;
import com.footlivetrack.demo.dto.TokenResponseDTO;
import com.footlivetrack.demo.dto.UserRequestDTO;
import com.footlivetrack.demo.dto.UserResponseDTO;
import jakarta.mail.MessagingException;

public interface AuthenticationService {
    UserResponseDTO registerUser(UserRequestDTO dto) throws MessagingException;
    void verifyUser(String token);
    TokenResponseDTO login(LoginDTO loginDTO);
}


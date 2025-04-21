package com.footlivetrack.demo.dto;

import com.footlivetrack.demo.entity.Role;
import lombok.Data;

@Data
public class UserResponseDTO {
    private Long id;
    private String firstName;
    private String lastName;
    private String email;
    private boolean verified;
    private Role role;
    private double balance;
}

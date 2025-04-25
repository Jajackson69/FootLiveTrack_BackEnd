package com.footlivetrack.demo.dto;

import lombok.Data;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

@Data
public class UserRequestDTO {

    @NotEmpty(message = "First name is required.")
    @Size(min = 2, message = "First name must be at least 2 characters long.")
    private String firstName;

    @NotEmpty(message = "Last name is required.")
    @Size(min = 2, message = "Last name must be at least 2 characters long.")
    private String lastName;

    @NotEmpty(message = "Email is required.")
    @Email(message = "Please provide a valid email address.")
    private String email;

    @NotEmpty(message = "Password is required.")
    @Size(min = 6, message = "Password must be at least 6 characters long.")
    private String password;
}

package com.footlivetrack.demo.entity;


import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;
import lombok.Builder;
import jakarta.persistence.*;
import java.util.Date;

@Entity
@Data //getters, setters, equals, hashCode and toString
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Table(name = "app_user")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String firstName;
    private String lastName;
    private String email;
    private String password; // Encrypted

    private boolean verified = false;
    private String verificationToken;
    private String resetToken;

    private double balance;

    private Date registrationDate;

    @Enumerated(EnumType.STRING)
    private Role role; // Admin, Better

}


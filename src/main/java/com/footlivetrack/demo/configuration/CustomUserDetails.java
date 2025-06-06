package com.footlivetrack.demo.configuration;

import com.footlivetrack.demo.domain.Role;
import com.footlivetrack.demo.domain.User;
import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.service.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@RequiredArgsConstructor
public class CustomUserDetails implements UserDetails {

    private final UserEntity userEntity;
    private final RoleToAuthorityConverter roleConverter;
    
    public CustomUserDetails(UserEntity userEntity) {
        this.userEntity = userEntity;
        this.roleConverter = new RoleToAuthorityConverter();
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        Role role = Role.valueOf(userEntity.getRole().name());
        return List.of(roleConverter.convert(role));
    }

    @Override
    public String getPassword() { return userEntity.getPassword(); }

    @Override
    public String getUsername() { return userEntity.getEmail(); }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return userEntity.getVerified() != null ? userEntity.getVerified() : false; }

    public UserEntity getUserEntity() {
        return userEntity;
    }

    public User toDomain() {
        try {
            // Ensure all required fields are properly initialized for admin users
            if (userEntity.getRole() != null && userEntity.getRole().name().equals("ADMIN")) {
                // For admin users, ensure all required fields have default values if null
                if (userEntity.getNames() == null) {
                    userEntity.setNames(new java.util.ArrayList<>());
                    if (userEntity.getNames().isEmpty()) {
                        userEntity.getNames().add("Admin");
                    }
                }
                
                // Set default values for other potentially null fields
                if (userEntity.getVerified() == null) {
                    userEntity.setVerified(true); // Admins should be verified by default
                }
                
                if (userEntity.getAddressVerified() == null) {
                    userEntity.setAddressVerified(false); // Default value
                }
            }
            
            return UserMapper.toDomain(userEntity);
        } catch (Exception e) {
            System.err.println("Error in CustomUserDetails.toDomain(): " + e.getMessage());
            e.printStackTrace();
            // Create a minimal valid User object to prevent null pointer exceptions
            return User.builder()
                    .id(userEntity.getId())
                    .email(userEntity.getEmail())
                    .verified(userEntity.getVerified() != null ? userEntity.getVerified() : true)
                    .role(userEntity.getRole() != null ? 
                          com.footlivetrack.demo.domain.Role.valueOf(userEntity.getRole().name()) : 
                          com.footlivetrack.demo.domain.Role.BETTER)
                    .names(userEntity.getNames() != null ? userEntity.getNames() : new java.util.ArrayList<>())
                    .balance(userEntity.getBalance())
                    .build();
        }
    }
}

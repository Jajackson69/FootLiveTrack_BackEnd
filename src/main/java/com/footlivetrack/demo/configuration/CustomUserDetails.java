package com.footlivetrack.demo.configuration;

import com.footlivetrack.demo.entity.UserEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class CustomUserDetails implements UserDetails {

    private final UserEntity userEntity;

    public CustomUserDetails(UserEntity userEntity) {
        this.userEntity = userEntity;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + userEntity.getRole().name()));
    }

    @Override
    public String getPassword() {
        return userEntity.getPassword();
    }

    @Override
    public String getUsername() {
        return userEntity.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;  // no expiry logic
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;  // no lock logic
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;  // credentials never expire
    }

    @Override
    public boolean isEnabled() {
        // only “enabled” if the user has verified their email
        return userEntity.isVerified();
    }
}

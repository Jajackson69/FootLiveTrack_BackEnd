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
    public boolean isEnabled() { return userEntity.isVerified(); }

    public User toDomain() {
        return UserMapper.toDomain(userEntity);
    }
}

package com.footlivetrack.demo.configuration;

import com.footlivetrack.demo.domain.Role;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;


@Component
public class RoleToAuthorityConverter {

    public SimpleGrantedAuthority convert(Role role) {
        return new SimpleGrantedAuthority("ROLE_" + role.name());
    }
}

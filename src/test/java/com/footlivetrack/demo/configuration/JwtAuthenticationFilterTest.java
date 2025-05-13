package com.footlivetrack.demo.configuration;

import com.footlivetrack.demo.entity.UserEntity;
import com.footlivetrack.demo.repository.interfaces.UserRepository;
import com.footlivetrack.demo.util.JwtUtil;
import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;

import jakarta.servlet.http.HttpServletResponse;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

class JwtAuthenticationFilterTest {
    private JwtAuthenticationFilter filter;
    private JwtUtil jwtUtil;
    private UserRepository userRepo;

    @BeforeEach
    void setUp() {
        jwtUtil = mock(JwtUtil.class);
        userRepo = mock(UserRepository.class);
        filter = new JwtAuthenticationFilter(jwtUtil, userRepo);
    }

    @Test
    void doFilter_IgnoresOpenEndpoints() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest("GET", "/users/login");
        MockHttpServletResponse res = new MockHttpServletResponse();
        filter.doFilterInternal(req, res, new MockFilterChain());
        // no auth set
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void doFilter_BadHeader() throws Exception {
        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bad token");
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilterInternal(req, res, new MockFilterChain());
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void doFilter_ValidToken_UserNotVerified() throws Exception {
        String token = "tok";
        when(jwtUtil.validateToken(token)).thenReturn(true);
        when(jwtUtil.getClaims(token)).thenReturn(Mockito.mock(Claims.class));
        Claims c = jwtUtil.getClaims(token);
        when(c.getSubject()).thenReturn("email@e.com");
        UserEntity u = new UserEntity(); u.setEmail("email@e.com"); u.setVerified(false);
        when(userRepo.findByEmail("email@e.com")).thenReturn(Optional.of(u));

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilterInternal(req, res, new MockFilterChain());
        assertThat(res.getStatus()).isEqualTo(HttpServletResponse.SC_FORBIDDEN);  // Check if status is forbidden
    }

    @Test
    void doFilter_ValidToken_UserVerified() throws Exception {
        String token = "tok";
        when(jwtUtil.validateToken(token)).thenReturn(true);
        Claims claims = mock(Claims.class);
        when(jwtUtil.getClaims(token)).thenReturn(claims);
        when(claims.getSubject()).thenReturn("email@e.com");
        UserEntity u = new UserEntity(); u.setEmail("email@e.com"); u.setVerified(true);
        when(userRepo.findByEmail("email@e.com")).thenReturn(Optional.of(u));

        MockHttpServletRequest req = new MockHttpServletRequest();
        req.addHeader("Authorization", "Bearer " + token);
        MockHttpServletResponse res = new MockHttpServletResponse();

        filter.doFilterInternal(req, res, new MockFilterChain());
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNotNull();  // Check authentication
    }
}

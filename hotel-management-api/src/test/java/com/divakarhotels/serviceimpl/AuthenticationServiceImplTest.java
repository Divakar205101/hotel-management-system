package com.divakarhotels.serviceimpl;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import com.divakarhotels.dto.request.LoginRequest;
import com.divakarhotels.security.CustomUserDetailsService;
import com.divakarhotels.security.JwtService;

import java.util.List;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private CustomUserDetailsService customUserDetailsService;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    private LoginRequest req;

    @BeforeEach
    void setup() {
        req = new LoginRequest("u@e.com", "pwd");
    }

    @Test
    void authenticate_success() {
        UserDetails user = User.withUsername("u@e.com").password("x").authorities(List.of()).build();

        when(authenticationManager.authenticate(any())).thenReturn(mock(Authentication.class));
        when(customUserDetailsService.loadUserByUsername("u@e.com")).thenReturn(user);
        when(jwtService.generateAccessToken(user)).thenReturn("A");
        when(jwtService.generateRefreshToken(user)).thenReturn("R");

        var resp = authService.authenticate(req);

        assertEquals("A", resp.getAccessToken());
        assertEquals("R", resp.getRefreshToken());

        verify(authenticationManager).authenticate(any());
        verify(customUserDetailsService).loadUserByUsername("u@e.com");
        verify(jwtService).generateAccessToken(user);
        verify(jwtService).generateRefreshToken(user);
    }

    @Test
    void authenticate_invalidPassword_throws() {
        when(authenticationManager.authenticate(any())).thenThrow(new BadCredentialsException("bad"));

        assertThrows(AuthenticationException.class, () -> authService.authenticate(req));

        verify(authenticationManager).authenticate(any());
        verifyNoMoreInteractions(customUserDetailsService, jwtService);
    }

    @Test
    void authenticate_invalidEmail_throws() {
        when(authenticationManager.authenticate(any())).thenReturn(mock(Authentication.class));
        when(customUserDetailsService.loadUserByUsername("u@e.com")).thenThrow(new org.springframework.security.core.userdetails.UsernameNotFoundException("no"));

        assertThrows(org.springframework.security.core.userdetails.UsernameNotFoundException.class, () -> authService.authenticate(req));

        verify(authenticationManager).authenticate(any());
        verify(customUserDetailsService).loadUserByUsername("u@e.com");
        verifyNoMoreInteractions(jwtService);
    }

    @Test
    void authenticate_disabledUser_throws() {
        when(authenticationManager.authenticate(any())).thenThrow(new DisabledException("disabled"));

        assertThrows(AuthenticationException.class, () -> authService.authenticate(req));

        verify(authenticationManager).authenticate(any());
        verifyNoMoreInteractions(customUserDetailsService, jwtService);
    }

    @Test
    void authenticate_lockedUser_throws() {
        when(authenticationManager.authenticate(any())).thenThrow(new LockedException("locked"));

        assertThrows(AuthenticationException.class, () -> authService.authenticate(req));

        verify(authenticationManager).authenticate(any());
        verifyNoMoreInteractions(customUserDetailsService, jwtService);
    }
}

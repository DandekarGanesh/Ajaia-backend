package com.example.demo.service;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.model.UserAccount;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.TokenService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AuthServiceTest {
    private UserRepository users;
    private AuthService auth;
    private BCryptPasswordEncoder encoder;

    @BeforeEach void setUp() {
        users = mock(UserRepository.class);
        encoder = new BCryptPasswordEncoder();
        auth = new AuthService(users, encoder, new TokenService("a-development-secret-long-enough-for-hmac"));
        when(users.existsByEmailIgnoreCase(any())).thenReturn(false);
        when(users.save(any(UserAccount.class))).thenAnswer(call -> call.getArgument(0));
    }

    @Test void registersSimplePasswordAndStoresOnlyHash() {
        AuthResponse response = auth.register(new RegisterRequest("Writer@Example.com", "1234"));
        assertEquals("writer@example.com", response.email());
        assertEquals("USER", response.role());
        verify(users).save(argThat(account -> !"1234".equals(account.getPasswordHash()) && encoder.matches("1234", account.getPasswordHash())));
    }

    @Test void loginIssuesTokenForCorrectPassword() {
        UserAccount account = new UserAccount("writer@example.com", encoder.encode("1234"), "USER");
        when(users.findByEmailIgnoreCase("writer@example.com")).thenReturn(Optional.of(account));
        AuthResponse response = auth.login(new LoginRequest("WRITER@example.com", "1234"));
        assertEquals("writer@example.com", response.email());
        assertNotNull(response.token());
    }

    @Test void rejectsInvalidPasswordAndDoesNotAllowEmptyPassword() {
        UserAccount account = new UserAccount("writer@example.com", encoder.encode("1234"), "USER");
        when(users.findByEmailIgnoreCase("writer@example.com")).thenReturn(Optional.of(account));
        assertThrows(ResponseStatusException.class, () -> auth.login(new LoginRequest("writer@example.com", "bad")));
        assertThrows(ResponseStatusException.class, () -> auth.register(new RegisterRequest("new@example.com", "")));
    }
}

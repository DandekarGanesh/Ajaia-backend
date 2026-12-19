package com.example.demo.controller;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.UserSummary;
import com.example.demo.model.UserAccount;
import com.example.demo.security.AuthInterceptor;
import com.example.demo.service.AuthService;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService auth;
    public AuthController(AuthService auth) { this.auth = auth; }
    @PostMapping("/register") public AuthResponse register(@RequestBody RegisterRequest request) { return auth.register(request); }
    @PostMapping("/login") public AuthResponse login(@RequestBody LoginRequest request) { return auth.login(request); }
    @GetMapping("/me") public UserSummary me(HttpServletRequest request) { return auth.summary((UserAccount) request.getAttribute(AuthInterceptor.USER_ATTRIBUTE)); }
}

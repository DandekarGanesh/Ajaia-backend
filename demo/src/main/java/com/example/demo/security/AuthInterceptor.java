package com.example.demo.security;

import com.example.demo.model.UserAccount;
import com.example.demo.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.server.ResponseStatusException;

@Component
public class AuthInterceptor implements HandlerInterceptor {
    public static final String USER_ATTRIBUTE = "authenticatedUser";
    private final TokenService tokens;
    private final UserRepository users;
    public AuthInterceptor(TokenService tokens, UserRepository users) { this.tokens = tokens; this.users = users; }

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod()) || request.getRequestURI().equals("/api/health") || request.getRequestURI().equals("/api/auth/login") || request.getRequestURI().equals("/api/auth/register")) return true;
        String header = request.getHeader("Authorization");
        String email = header != null && header.startsWith("Bearer ") ? tokens.readEmail(header.substring(7)) : null;
        UserAccount user = email == null ? null : users.findByEmailIgnoreCase(email).orElse(null);
        if (user == null) throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Sign in to continue");
        request.setAttribute(USER_ATTRIBUTE, user);
        return true;
    }
}

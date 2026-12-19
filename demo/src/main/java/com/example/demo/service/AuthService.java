package com.example.demo.service;

import com.example.demo.dto.AuthResponse;
import com.example.demo.dto.LoginRequest;
import com.example.demo.dto.RegisterRequest;
import com.example.demo.dto.UserSummary;
import com.example.demo.model.UserAccount;
import com.example.demo.repository.UserRepository;
import com.example.demo.security.TokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class AuthService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final TokenService tokens;
    public AuthService(UserRepository users, PasswordEncoder passwords, TokenService tokens) { this.users = users; this.passwords = passwords; this.tokens = tokens; }

    public AuthResponse register(RegisterRequest request) {
        String email = normalizeEmail(request == null ? null : request.email());
        String password = request == null ? null : request.password();
        validatePassword(password);
        if (users.existsByEmailIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.CONFLICT, "An account with this email already exists");
        return response(users.save(new UserAccount(email, passwords.encode(password), "USER")));
    }
    public AuthResponse login(LoginRequest request) {
        String email = normalizeEmail(request == null ? null : request.email());
        String password = request == null ? null : request.password();
        UserAccount account = users.findByEmailIgnoreCase(email).orElse(null);
        if (account == null || password == null || !passwords.matches(password, account.getPasswordHash()))
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Email or password is incorrect");
        return response(account);
    }
    public AuthResponse response(UserAccount user) { return new AuthResponse(tokens.issue(user.getEmail()), user.getEmail(), user.getRole()); }
    public UserSummary summary(UserAccount account) { return new UserSummary(account.getId(), account.getEmail(), account.getRole(), account.getCreatedAt()); }
    public List<UserSummary> search(String query, String currentEmail) {
        String term = query == null ? "" : query.trim();
        if (term.length() < 2) return List.of();
        return users.findTop10ByEmailContainingIgnoreCaseAndRoleOrderByEmailAsc(term, "USER").stream()
                .filter(account -> !account.getEmail().equalsIgnoreCase(currentEmail)).map(this::summary).toList();
    }
    public List<UserSummary> allUsers() { return users.findAllByOrderByCreatedAtDesc().stream().map(this::summary).toList(); }
    private String normalizeEmail(String value) {
        String email = value == null ? "" : value.trim().toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches() || email.length() > 254) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid email address");
        return email;
    }
    private void validatePassword(String value) {
        int bytes = value == null ? 0 : value.getBytes(StandardCharsets.UTF_8).length;
        if (bytes == 0) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required");
        if (bytes > 72) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Password must be 72 bytes or fewer");
    }
}

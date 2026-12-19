package com.example.demo.config;

import com.example.demo.model.UserAccount;
import com.example.demo.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class AdminSeeder implements ApplicationRunner {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    @Value("${app.admin.email:admin@ajaia.com}") private String adminEmail;
    @Value("${app.admin.password:1234}") private String adminPassword;
    public AdminSeeder(UserRepository users, PasswordEncoder passwords) { this.users = users; this.passwords = passwords; }
    @Override public void run(ApplicationArguments args) {
        String email = adminEmail.trim().toLowerCase(Locale.ROOT);
        UserAccount account = users.findByEmailIgnoreCase(email).orElseGet(() -> new UserAccount(email, "", "USER"));
        for (UserAccount existing : users.findAllByOrderByCreatedAtDesc()) {
            if ("ADMIN".equals(existing.getRole()) && !existing.getEmail().equalsIgnoreCase(email)) {
                existing.setRole("USER");
                users.save(existing);
            }
        }
        account.setRole("ADMIN");
        account.setPasswordHash(passwords.encode(adminPassword));
        users.save(account);
    }
}

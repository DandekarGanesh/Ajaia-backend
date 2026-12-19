package com.example.demo.controller;

import com.example.demo.dto.UserSummary;
import com.example.demo.model.UserAccount;
import com.example.demo.security.AuthInterceptor;
import com.example.demo.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final AuthService auth;
    public UserController(AuthService auth) { this.auth = auth; }
    @GetMapping("/search")
    public List<UserSummary> search(@RequestParam String q, HttpServletRequest request) {
        UserAccount current = (UserAccount) request.getAttribute(AuthInterceptor.USER_ATTRIBUTE);
        return auth.search(q, current.getEmail());
    }
}

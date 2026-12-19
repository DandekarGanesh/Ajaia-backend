package com.example.demo.controller;

import com.example.demo.dto.UserSummary;
import com.example.demo.model.Document;
import com.example.demo.model.UserAccount;
import com.example.demo.repository.DocumentRepository;
import com.example.demo.security.AuthInterceptor;
import com.example.demo.service.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    private final AuthService auth;
    private final DocumentRepository documents;
    public AdminController(AuthService auth, DocumentRepository documents) { this.auth = auth; this.documents = documents; }
    @GetMapping("/users") public List<UserSummary> users(HttpServletRequest request) { requireAdmin(request); return auth.allUsers(); }
    @GetMapping("/documents") public List<Document> documents(HttpServletRequest request) { requireAdmin(request); return documents.findAll(); }
    private void requireAdmin(HttpServletRequest request) {
        UserAccount account = (UserAccount) request.getAttribute(AuthInterceptor.USER_ATTRIBUTE);
        if (!"ADMIN".equals(account.getRole())) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Admin access required");
    }
}

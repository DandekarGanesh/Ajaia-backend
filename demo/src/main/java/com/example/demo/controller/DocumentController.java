package com.example.demo.controller;

import com.example.demo.dto.CreateDocumentRequest;
import com.example.demo.dto.ShareDocumentRequest;
import com.example.demo.dto.UpdateDocumentRequest;
import com.example.demo.model.Document;
import com.example.demo.model.UserAccount;
import com.example.demo.security.AuthInterceptor;
import com.example.demo.service.DocumentService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletRequest;

import java.util.List;

@RestController
@RequestMapping("/api/documents")
public class DocumentController {
    private final DocumentService service;
    public DocumentController(DocumentService service) { this.service = service; }

    @GetMapping
    public List<Document> list(HttpServletRequest request) { return service.list(currentUser(request)); }
    @GetMapping("/{id}")
    public Document get(@PathVariable String id, HttpServletRequest request) { return service.get(id, currentUser(request)); }
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Document create(@RequestBody CreateDocumentRequest request, HttpServletRequest servletRequest) { return service.create(request, currentUser(servletRequest)); }
    @PutMapping("/{id}")
    public Document update(@PathVariable String id, @RequestBody UpdateDocumentRequest request, HttpServletRequest servletRequest) { return service.update(id, request, currentUser(servletRequest)); }
    @PostMapping("/{id}/share")
    public Document share(@PathVariable String id, @RequestBody ShareDocumentRequest request, HttpServletRequest servletRequest) { return service.share(id, request, currentUser(servletRequest)); }
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id, HttpServletRequest request) { service.delete(id, currentUser(request)); }
    private String currentUser(HttpServletRequest request) { return ((UserAccount) request.getAttribute(AuthInterceptor.USER_ATTRIBUTE)).getEmail(); }
}

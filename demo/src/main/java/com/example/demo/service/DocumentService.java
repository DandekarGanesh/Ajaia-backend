package com.example.demo.service;

import com.example.demo.dto.CreateDocumentRequest;
import com.example.demo.dto.ShareDocumentRequest;
import com.example.demo.dto.UpdateDocumentRequest;
import com.example.demo.model.Document;
import com.example.demo.repository.DocumentRepository;
import com.example.demo.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

@Service
public class DocumentService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private final DocumentRepository repository;
    private final UserRepository users;

    public DocumentService(DocumentRepository repository, UserRepository users) { this.repository = repository; this.users = users; }

    public List<Document> list(String user) {
        String normalized = requireUser(user);
        return repository.findByOwnerIgnoreCaseOrSharedWithContainingIgnoreCaseOrderByUpdatedAtDesc(normalized, normalized);
    }

    public Document get(String id, String user) {
        Document document = find(id);
        authorize(document, requireUser(user));
        return document;
    }

    public Document create(CreateDocumentRequest request, String user) {
        String owner = requireUser(user);
        String title = validateTitle(request == null ? null : request.title());
        String content = request == null || request.content() == null ? "" : request.content();
        return repository.save(new Document(title, content, owner));
    }

    public Document update(String id, UpdateDocumentRequest request, String user) {
        Document document = find(id);
        if (!document.getOwner().equalsIgnoreCase(requireUser(user)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner can edit this document");
        if (request == null || (request.title() == null && request.content() == null))
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Provide a title or content to update");
        if (request.title() != null) document.setTitle(validateTitle(request.title()));
        if (request.content() != null) document.setContent(request.content());
        document.setUpdatedAt(Instant.now());
        return repository.save(document);
    }

    public Document share(String id, ShareDocumentRequest request, String user) {
        Document document = find(id);
        if (!document.getOwner().equalsIgnoreCase(requireUser(user)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner can share this document");
        String email = request == null || request.email() == null ? "" : request.email().trim().toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Enter a valid email address");
        if (!users.existsByEmailIgnoreCase(email)) throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No account exists for this email");
        if (!email.equalsIgnoreCase(document.getOwner()) && document.getSharedWith().stream().noneMatch(email::equalsIgnoreCase))
            document.getSharedWith().add(email);
        document.setUpdatedAt(Instant.now());
        return repository.save(document);
    }

    public void delete(String id, String user) {
        Document document = find(id);
        if (!document.getOwner().equalsIgnoreCase(requireUser(user)))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Only the owner can delete this document");
        repository.delete(document);
    }

    private Document find(String id) {
        if (id == null || id.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Document ID is required");
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Document not found"));
    }
    private void authorize(Document document, String user) {
        if (!document.getOwner().equalsIgnoreCase(user) && document.getSharedWith().stream().noneMatch(user::equalsIgnoreCase))
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have access to this document");
    }
    private String validateTitle(String title) {
        String clean = title == null ? "" : title.trim();
        if (clean.isBlank()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title is required");
        if (clean.length() > 120) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Title must be 120 characters or fewer");
        return clean;
    }
    private String requireUser(String user) {
        String clean = user == null ? "" : user.trim().toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(clean).matches()) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A valid user email is required");
        return clean;
    }
}

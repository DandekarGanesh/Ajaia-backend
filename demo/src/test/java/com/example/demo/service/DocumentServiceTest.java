package com.example.demo.service;

import com.example.demo.dto.CreateDocumentRequest;
import com.example.demo.dto.ShareDocumentRequest;
import com.example.demo.dto.UpdateDocumentRequest;
import com.example.demo.model.Document;
import com.example.demo.repository.DocumentRepository;
import com.example.demo.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class DocumentServiceTest {
    private DocumentRepository repository;
    private UserRepository users;
    private DocumentService service;
    private Document document;

    @BeforeEach
    void setUp() {
        repository = mock(DocumentRepository.class);
        users = mock(UserRepository.class);
        service = new DocumentService(repository, users);
        document = new Document("Notes", "<p>Draft</p>", "owner@example.com");
        document.setId("doc-1");
        when(repository.findById("doc-1")).thenReturn(Optional.of(document));
        when(repository.save(any(Document.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(users.existsByEmailIgnoreCase(any())).thenReturn(true);
    }

    @Test
    void createsDocumentForNormalizedOwner() {
        Document created = service.create(new CreateDocumentRequest("  Plan  ", "<p>Hi</p>"), "OWNER@example.com");
        assertEquals("Plan", created.getTitle());
        assertEquals("owner@example.com", created.getOwner());
        verify(repository).save(created);
    }

    @Test
    void rejectsBlankTitle() {
        assertThrows(ResponseStatusException.class,
                () -> service.create(new CreateDocumentRequest("  ", ""), "owner@example.com"));
        verify(repository, never()).save(any());
    }

    @Test
    void sharedUserCanOpenButOnlyOwnerCanShare() {
        document.getSharedWith().add("reader@example.com");
        assertSame(document, service.get("doc-1", "reader@example.com"));
        assertThrows(ResponseStatusException.class,
                () -> service.share("doc-1", new ShareDocumentRequest("another@example.com"), "reader@example.com"));
    }

    @Test
    void ownerCanShareButCollaboratorCannotEdit() {
        Document shared = service.share("doc-1", new ShareDocumentRequest("reader@example.com"), "owner@example.com");
        assertTrue(shared.getSharedWith().contains("reader@example.com"));
        ResponseStatusException exception = assertThrows(ResponseStatusException.class,
                () -> service.update("doc-1", new UpdateDocumentRequest("Changed title", "<p>Revised</p>"), "reader@example.com"));
        assertEquals(403, exception.getStatusCode().value());
        assertEquals("Notes", document.getTitle());
        assertEquals("<p>Draft</p>", document.getContent());
    }

    @Test
    void ownerCanEditTitleAndContent() {
        Document updated = service.update("doc-1", new UpdateDocumentRequest("Updated notes", "<p>Revised</p>"), "owner@example.com");
        assertEquals("Updated notes", updated.getTitle());
        assertEquals("<p>Revised</p>", updated.getContent());
    }
}

package com.example.demo.repository;

import com.example.demo.model.Document;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface DocumentRepository extends MongoRepository<Document, String> {
    List<Document> findByOwnerIgnoreCaseOrSharedWithContainingIgnoreCaseOrderByUpdatedAtDesc(String owner, String sharedWith);
}

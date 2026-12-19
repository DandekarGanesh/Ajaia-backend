package com.example.demo.repository;

import com.example.demo.model.UserAccount;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends MongoRepository<UserAccount, String> {
    Optional<UserAccount> findByEmailIgnoreCase(String email);
    boolean existsByEmailIgnoreCase(String email);
    Optional<UserAccount> findFirstByRole(String role);
    List<UserAccount> findTop10ByEmailContainingIgnoreCaseAndRoleOrderByEmailAsc(String email, String role);
    List<UserAccount> findAllByOrderByCreatedAtDesc();
    long countByRole(String role);
}

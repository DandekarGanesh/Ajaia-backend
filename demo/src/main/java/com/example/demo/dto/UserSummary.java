package com.example.demo.dto;

import java.time.Instant;

public record UserSummary(String id, String email, String role, Instant createdAt) {}

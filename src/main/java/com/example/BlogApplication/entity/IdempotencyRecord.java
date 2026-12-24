package com.example.BlogApplication.entity;


import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "idempotency_records", uniqueConstraints = {@UniqueConstraint(columnNames = {"idempotency_key", "user_id", "endpoint"})})
public class IdempotencyRecord {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "idempotency_key", nullable = false)
    private String idempotencyKey;

    @Column(nullable = false)
    private String userId;

    @Column(nullable = false)
    private String endpoint;

    @Column(nullable = false)
    private String requestHash;

    @Column(nullable = false)
    private String status;

    @Column(columnDefinition = "TEXT")
    private String responseBody;

    private Integer responseStatusCode;

    @Column(nullable = false)
    private LocalDateTime createdAt;
}


package com.example.BlogApplication.repository;

import com.example.BlogApplication.entity.IdempotencyRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface IdempotencyRecordRepository extends JpaRepository<IdempotencyRecord, UUID> {
    Optional<IdempotencyRecord> findByIdempotencyKeyAndUserIdAndEndpoint(String idempotencyKey, String userId, String endpoint);
}

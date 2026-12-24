package com.example.BlogApplication.service;

import com.example.BlogApplication.entity.IdempotencyRecord;
import com.example.BlogApplication.repository.IdempotencyRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class IdempotencyService {
    private final IdempotencyRecordRepository recordRepository;

    public Optional<IdempotencyRecord> findExistingRecord(String idempotencyKey, String userId, String endpoint) {
        return recordRepository.findByIdempotencyKeyAndUserIdAndEndpoint(idempotencyKey, userId, endpoint);
    }
    public IdempotencyRecord saveRecord(IdempotencyRecord record) {
        return recordRepository.save(record);
    }
    public String generateRequestHash(String requestData) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(requestData.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
    public IdempotencyRecord createRecord(String idempotencyKey, String userId, String endpoint, String requestHash) {
        IdempotencyRecord record = new IdempotencyRecord();
        record.setIdempotencyKey(idempotencyKey);
        record.setUserId(userId);
        record.setEndpoint(endpoint);
        record.setRequestHash(requestHash);
        record.setStatus("PROCESSING");
        record.setCreatedAt(LocalDateTime.now());
        return recordRepository.save(record);
    }
    public void completeRecord(IdempotencyRecord record, String responseBody, int responseStatusCode) {
        record.setResponseBody(responseBody);
        record.setResponseStatusCode(responseStatusCode);
        record.setStatus("COMPLETED");
        recordRepository.save(record);
    }
    public String generateRequestHash(String requestData, byte[] imageData) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(requestData.getBytes(StandardCharsets.UTF_8));
            if (imageData != null) {
                digest.update(imageData);
            }
            return HexFormat.of().formatHex(digest.digest());
        }
        catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }
    public void failRecord(IdempotencyRecord record) {
        record.setStatus("FAILED");
        recordRepository.save(record);
    }
}

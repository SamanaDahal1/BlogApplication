package com.example.BlogApplication.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HexFormat;


@Service
@RequiredArgsConstructor
public class TokenBlacklistService {

    private final StringRedisTemplate redisTemplate;

    private String getKey(String token) {
      try {
          return "blacklist:" + HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.UTF_8)));
      } catch (NoSuchAlgorithmException e) {
          throw new IllegalStateException("SHA-256 algorithm not available", e);      }
    }

    public void blacklistToken(String token, Duration expiration){
        if (expiration.isNegative() || expiration.isZero()) {
            return;
        }
        redisTemplate.opsForValue().set(getKey(token), "logged_out", expiration);

    }

    public boolean isBlacklisted(String token) {
        return Boolean.TRUE.equals(redisTemplate.hasKey(getKey(token)));

    }
}
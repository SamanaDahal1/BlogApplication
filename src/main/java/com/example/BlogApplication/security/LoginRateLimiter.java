package com.example.BlogApplication.security;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class LoginRateLimiter {
    private final Map<String,LoginAttempt> attemptMap = new ConcurrentHashMap<>();
}

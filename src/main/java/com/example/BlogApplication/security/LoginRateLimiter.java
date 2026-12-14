package com.example.BlogApplication.security;

import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
@Component
public class LoginRateLimiter {
    private final Map<String, LoginAttempt> attemptMap = new ConcurrentHashMap<>();

    public LoginAttempt getLoginAttempt(String ipAddress) {
        return attemptMap.computeIfAbsent(ipAddress, key -> new LoginAttempt());
    }
    public boolean isBlocked(String ipAddress){
        LoginAttempt attempt = getLoginAttempt(ipAddress);
        if(attempt.isWindowExpired()){
            attempt.resetWindow();
        }
        return attempt.getFailedAttempts() >= 5;
    }
    public void recordFailedAttempt(String ipAddress){
        LoginAttempt attempt= getLoginAttempt(ipAddress);
        attempt.incrementFailedAttempts();
    }
    public void recordSuccessfulLogin(String ipAddress){
        attemptMap.remove(ipAddress);
    }
}
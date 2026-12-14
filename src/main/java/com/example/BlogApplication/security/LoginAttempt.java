package com.example.BlogApplication.security;

import lombok.Getter;

@Getter
public class LoginAttempt {
    private int failedAttempts= 0;
    private long windowStart = System.currentTimeMillis();

    public  void incrementFailedAttempts(){
        failedAttempts++;
    }
    public void resetWindow(){
        failedAttempts=0;
        windowStart=System.currentTimeMillis();
    }
    public boolean isWindowExpired(){
        long store = System.currentTimeMillis()-windowStart;
        return store >= 900000;
    }
}


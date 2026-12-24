package com.example.BlogApplication.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Service
public class JwtService {
    @Value("${jwt.secret}")
    private String secret;
    @Value("${jwt.expiration}")
    private long expire;
        public String generateToken(String email){
            Map<String,Object> claims = new HashMap<>();
            return Jwts.builder()
                    .claims()
                    .add(claims)
                    .subject(email)
                    .issuedAt(new Date(System.currentTimeMillis()))
                    .expiration(new Date(System.currentTimeMillis()+expire))
                    .and()
                    .signWith(getSignKey())
                    .compact();
        }
        private Key getSignKey(){
            byte[] keyBytes = Decoders.BASE64.decode(secret);
            return Keys.hmacShaKeyFor(keyBytes);
        }
        public String extractEmail(String secret){
            return Jwts.parser()
                    .verifyWith((SecretKey) getSignKey())
                    .zip()
                    .clear()
                    .and()
                    .build()
                    .parseSignedClaims(secret)
                    .getPayload()
                    .getSubject();
        }
    public boolean valid(String token, UserDetails user) {

        Claims claims = Jwts.parser()
                .verifyWith((SecretKey) getSignKey())
                .zip()
                .clear()
                .and()
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String email = claims.getSubject();
        Date expiration = claims.getExpiration();

        boolean emailMatch = user.getUsername().equalsIgnoreCase(email);
        boolean notExpired = expiration.after(new Date());

        return emailMatch && notExpired;
    }
     public Date extractExpiration(String token){
            return Jwts.parser()
                    .verifyWith((SecretKey) getSignKey())
                    .zip()
                    .clear()
                    .and()
                    .build()
                    .parseSignedClaims(token)
                    .getPayload()
                    .getExpiration();
     }
}

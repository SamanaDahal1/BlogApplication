package com.example.BlogApplication.controller;

import com.example.BlogApplication.dto.*;
import com.example.BlogApplication.security.JwtService;
import com.example.BlogApplication.service.PasswordResetService;
import com.example.BlogApplication.service.TokenBlacklistService;
import com.example.BlogApplication.service.UserService;
import io.jsonwebtoken.JwtException;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.Duration;
import java.time.Instant;
import java.util.Date;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;
    private final JwtService jwtService;
    private final TokenBlacklistService blacklistService;
    private final PasswordResetService passwordResetService;

    @PostMapping(value = "/register",consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<RegisterResponse>> registerResponse (@Valid @RequestPart("request") RegisterRequest request, @RequestPart(value = "image",required = false) MultipartFile image){
        RegisterResponse response =userService.register(request,image);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("User register successfully",201,response));
    }
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login (@Valid @RequestBody LoginRequest request, HttpServletRequest httpRequest){
        String ipAddress = httpRequest.getRemoteAddr();
       LoginResponse loginResponse= userService.login(request,ipAddress);
       return ResponseEntity.ok(ApiResponse.success("Login in successfully",200,loginResponse));
    }
    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<Void>> logout(HttpServletRequest httpRequest) {
        String authorizationToken = httpRequest.getHeader("Authorization");
        if (authorizationToken != null && authorizationToken.startsWith("Bearer ")) {
            String token = authorizationToken.substring(7);
            try {
                String authenticatedEmail = SecurityContextHolder.getContext().getAuthentication().getName();
                String tokenEmail = jwtService.extractEmail(token);
                if(!authenticatedEmail.equalsIgnoreCase(tokenEmail)){
                    return ResponseEntity.status(HttpStatus.FORBIDDEN).body(ApiResponse.error("Access Denied",403));
                }
                Date date = jwtService.extractExpiration(token);
                boolean checkTakeRedis = blacklistService.isBlacklisted(token);
                if (!checkTakeRedis) {
                    Duration remainingTime = Duration.between(Instant.now(), date.toInstant());
                    blacklistService.blacklistToken(token, remainingTime);
                }
                return ResponseEntity.ok(ApiResponse.success("Successfully logout", 200, null));
            } catch (JwtException | IllegalArgumentException e) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Log in again or attach valid credentials", 401));

            }
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(ApiResponse.error("Log in again or attach valid credentials", 401));
    }
    @PostMapping("/forgot-password")
    public ResponseEntity<ApiResponse<String>>forgotPassword(@RequestParam String email) throws MessagingException {
        passwordResetService.requestPasswordReset(email);
        return ResponseEntity.ok(ApiResponse.success("If the email is registered, a password reset OTP has been sent.",200,null));
    }
    @PostMapping("/verify-otp")
    public ResponseEntity<ApiResponse<String>> verifyOTP(@RequestParam String email, @RequestParam String otp) {
        boolean verified = passwordResetService.verifyOTP(email, otp);
        if (!verified) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Invalid or expired OTP.",400,null));
        }
        return ResponseEntity.ok(ApiResponse.success("OTP verified successfully.",200,null));
    }
    @PostMapping("/reset-password")
    public ResponseEntity<ApiResponse<String>> resetPassword(@RequestParam String email, @RequestParam String newPassword) {
        boolean reset = passwordResetService.resetPassword(email, newPassword);
        if (!reset) {
            return ResponseEntity.badRequest().body(ApiResponse.error("Password reset failed. Verify your OTP first.",400,null));
        }
        return ResponseEntity.ok(ApiResponse.success("Password reset successfully.",200,null));
    }
}

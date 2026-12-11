package com.example.BlogApplication.controller;

import com.example.BlogApplication.dto.*;
import com.example.BlogApplication.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final UserService userService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<RegisterResponse>> registerResponse (@Valid @RequestBody RegisterRequest request){
        RegisterResponse response =userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("User register successfully",response));
    }
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login (@Valid @RequestBody LoginRequest request){
       LoginResponse loginResponse= userService.login(request);
       return ResponseEntity.ok(ApiResponse.success("Login in successfully",loginResponse));
    }
}

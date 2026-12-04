package com.example.BlogApplication.controller;

import com.example.BlogApplication.dto.LoginRequest;
import com.example.BlogApplication.dto.LoginResponse;
import com.example.BlogApplication.dto.RegisterRequest;
import com.example.BlogApplication.dto.RegisterResponse;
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
    public ResponseEntity<RegisterResponse> registerResponse (@Valid @RequestBody RegisterRequest request){
        RegisterResponse response =userService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login (@Valid @RequestBody LoginRequest request){
       LoginResponse loginResponse= userService.login(request);
       return ResponseEntity.ok(loginResponse);
    }
}

package com.example.BlogApplication.dto;

import com.example.BlogApplication.entity.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
public class LoginResponse {
    private UUID id;
    private String name;
    private String email;
    private Role role;
    private String token;
}

package com.example.BlogApplication.dto;

import com.example.BlogApplication.entity.Role;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Setter
@Getter
public class RegisterResponse {
    private UUID id;
    private String name;
    private String email;
    private Role role;
    private String profileImage;
}

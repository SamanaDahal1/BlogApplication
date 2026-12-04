package com.example.BlogApplication.dto;

import com.example.BlogApplication.entity.Role;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
public class RegisterResponse {
    private Long id;
    private String name;
    private String email;
    private Role role;
}

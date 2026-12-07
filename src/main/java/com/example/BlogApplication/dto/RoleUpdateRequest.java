package com.example.BlogApplication.dto;

import com.example.BlogApplication.entity.Role;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter

public class RoleUpdateRequest {
    @NotNull
    private Role role;
}

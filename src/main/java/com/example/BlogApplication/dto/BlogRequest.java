package com.example.BlogApplication.dto;

import com.example.BlogApplication.entity.BlogStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class BlogRequest {
    @NotBlank
    @Size(max=150)
    private String title;
    @NotBlank
    private String content;
    @NotBlank
    @Size(max = 100)
    private String author;
    private String category;
    private BlogStatus blogStatus;
}

package com.example.BlogApplication.dto;

import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
public class CachedBlogResponse {
    private UUID id;
    private String title;
    private String content;
    private String author;
    private LocalDateTime createdAt;
    private String category;
    private Set<TagResponse> tags;
    private String coverImagePath;
}


package com.example.BlogApplication.dto;

import com.example.BlogApplication.entity.BlogStatus;
import com.example.BlogApplication.entity.Tag;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class BlogResponse {
    private UUID id;
    private String title;
    private String content;
    private String author;
    private LocalDateTime createdAt;
    private boolean fav = false;
    private Long favCount;
    private String category;
    private Long views;
    private BlogStatus blogStatus;
    private Long likes;
    private boolean liked;
    private Set<TagResponse> tags = new HashSet<>();
    private String coverImagePath;
}

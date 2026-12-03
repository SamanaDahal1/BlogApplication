package com.example.BlogApplication.dto;

import com.example.BlogApplication.entity.BlogStatus;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
@Getter
@Setter
@NoArgsConstructor
public class BlogResponse {
    private Long id;
    private String title;
    private String content;
    private String author;
    private LocalDateTime createdAt;
    private boolean fav = false;
    private String category;
    private Long views;
    private BlogStatus blogStatus;
    private Long likes;
}

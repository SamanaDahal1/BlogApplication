package com.example.BlogApplication.document;

import jakarta.persistence.Id;
import lombok.Getter;
import lombok.Setter;
import org.springframework.data.elasticsearch.annotations.Document;

import java.time.LocalDateTime;
import java.util.List;

@Document(indexName = "blogs")
@Getter
@Setter
public class BlogDocument {
    @Id
    private String id;
    private String title;
    private String content;
    private String author;
    private String category;
    private List<String> tags;
    private String status;
    private LocalDateTime createdAt;
}

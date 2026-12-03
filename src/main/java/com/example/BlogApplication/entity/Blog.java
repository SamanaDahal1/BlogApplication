package com.example.BlogApplication.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name="blogs")
@Getter
@Setter
public class Blog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;
    @NotBlank
    @Size(max=150)
    @Column(name="title")
    private String title;
    @NotBlank
    @Column(name="content")
    private String content;
    @NotBlank
    @Size(max = 100)
    @Column(name= "author")
    private String author;
    @Column(name = "createdAt")
    private LocalDateTime createdAt;
    @PrePersist
    void setCreatedAtBeforeInsert() {
        this.setCreatedAt(LocalDateTime.now());
    }
    private boolean fav = false;
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;
    @Column(name = "views")
    private Long views = 0L;
    @Enumerated(EnumType.STRING)
    @Column(name="status")
    private BlogStatus blogStatus = BlogStatus.DRAFT;
    @Column(name ="likes")
    private Long likes =0L;
    @ManyToMany
    @JoinTable(name ="blog_tags",joinColumns = @JoinColumn(name = "blog_id"),inverseJoinColumns = @JoinColumn(name = "blog_name"))
    private Set<Tag> tags = new HashSet<>();
}

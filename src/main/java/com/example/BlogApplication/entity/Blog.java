package com.example.BlogApplication.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name="blogs")
@Getter
@Setter
public class Blog {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @NotBlank
    @Size(max=150)
    @Column(name="title")
    private String title;

    @Lob
    @NotBlank
    @Column(name="content",columnDefinition = "LONGTEXT")
    private String content;

    @ManyToOne
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

    @Column(name = "createdAt")
    private LocalDateTime createdAt;

    @PrePersist
    void setCreatedAtBeforeInsert() {
        this.setCreatedAt(LocalDateTime.now());
    }
    @ManyToOne
    @JoinColumn(name = "category_id")
    private Category category;

    @Column(name = "views")
    private Long views = 0L;

    @Enumerated(EnumType.STRING)
    @Column(name="status")
    private BlogStatus blogStatus = BlogStatus.DRAFT;

    @ManyToMany
    @JoinTable(name ="blog_tags",joinColumns = @JoinColumn(name = "blog_id"),inverseJoinColumns = @JoinColumn(name = "tag_id"))
    private Set<Tag> tags = new HashSet<>();

    @Column(name = "cover_image")
    private String coverImagePath;

}

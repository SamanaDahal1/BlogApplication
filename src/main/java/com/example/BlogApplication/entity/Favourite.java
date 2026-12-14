package com.example.BlogApplication.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.UUID;

@Entity
@Getter
@Setter
@Table(name = "favourite",
        uniqueConstraints = {@UniqueConstraint(columnNames = {"user_id","blog_id"})})
public class Favourite {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "user_id",nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "blog_id",nullable = false)
    private Blog blog;
}

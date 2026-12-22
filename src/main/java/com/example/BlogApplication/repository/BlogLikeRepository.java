package com.example.BlogApplication.repository;

import com.example.BlogApplication.entity.BlogLike;
import com.example.BlogApplication.entity.BlogStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface BlogLikeRepository extends JpaRepository<BlogLike, UUID> {
    boolean existsByUser_IdAndBlog_Id(UUID userId, UUID blogId);
    Optional<BlogLike> findByUser_IdAndBlog_Id(UUID userId, UUID blogId);
    long countByBlog_Id(UUID blogId);
    Page<BlogLike> findByUser_IdAndBlog_BlogStatus(UUID userId, BlogStatus blogStatus, Pageable pageable);
}

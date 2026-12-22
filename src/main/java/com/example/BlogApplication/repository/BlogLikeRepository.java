package com.example.BlogApplication.repository;

import com.example.BlogApplication.entity.BlogLike;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface BlogLikeRepository extends JpaRepository<BlogLike, UUID> {
    boolean existsByUser_IdAndBlog_Id(UUID userId, UUID blogId);
    Optional<BlogLike> findByUser_IdAndBlog_Id(UUID userId, UUID blogId);
    long countByBlog_Id(UUID blogId);
    Page<BlogLike> findByUser_Id(UUID userId, Pageable pageable);

}

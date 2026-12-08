package com.example.BlogApplication.repository;

import com.example.BlogApplication.entity.BlogLike;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BlogLikeRepository extends JpaRepository<BlogLike,Long> {
    boolean existsByUser_IdAndBlog_Id(Long userId, Long blogId);
    Optional<BlogLike> findByUser_IdAndBlog_Id(Long userId, Long blogId);
    long countByBlog_Id(Long blogId);

}

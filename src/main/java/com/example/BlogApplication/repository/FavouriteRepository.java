package com.example.BlogApplication.repository;

import com.example.BlogApplication.entity.Favourite;
import org.springframework.data.domain.Page;
import org.springframework.data.jpa.repository.JpaRepository;

import java.awt.print.Pageable;
import java.util.Optional;

public interface FavouriteRepository extends JpaRepository<Favourite,Long> {
    boolean existsByUser_IdAndBlog_Id(Long userId, Long blogId);
    Page<Favourite> findByUser_Id(Long userId, Pageable pageable);
    Optional<Favourite> findByUser_IdAndBlog_Id(Long userId, Long blogId);
}

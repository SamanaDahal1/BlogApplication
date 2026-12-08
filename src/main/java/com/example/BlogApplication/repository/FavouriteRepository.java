package com.example.BlogApplication.repository;

import com.example.BlogApplication.entity.BlogStatus;
import com.example.BlogApplication.entity.Favourite;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface FavouriteRepository extends JpaRepository<Favourite,Long> {
    boolean existsByUser_IdAndBlog_Id(Long userId, Long blogId);
    Page<Favourite> findByUser_Id(Long userId, Pageable pageable);
    Optional<Favourite> findByUser_IdAndBlog_Id(Long userId, Long blogId);
    @Query("select f from Favourite f where f.user.id = :userId and (f.blog.blogStatus = :published or (f.blog.blogStatus = :draft and f.blog.user.email = :email))")
    Page<Favourite> findVisibleFavouritesForAuthor(@Param("userId") Long userId, @Param("published") BlogStatus published, @Param("draft") BlogStatus draft, @Param("email") String email, Pageable pageable);
    Page<Favourite> findByUser_IdAndBlog_BlogStatus(Long userId, BlogStatus blogStatus, Pageable pageable);
    long countByBlog_Id(Long blogId);
}

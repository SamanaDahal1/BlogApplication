package com.example.BlogApplication.repository;

import com.example.BlogApplication.entity.Blog;
import com.example.BlogApplication.entity.BlogStatus;
import com.example.BlogApplication.entity.Favourite;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

/*
Generic type
Blog: which table should repository manage
UUID: its primary key
*/
public interface BlogRepository extends JpaRepository <Blog, UUID>{
    @Query("select b from Blog b" +
            " where (b.blogStatus = :published or " +
            "(b.blogStatus = :draft and " +
            "b.user.email = :email)) and " +
            "(lower(b.title) like " +
            "lower(concat('%', :keyword, '%')) or " +
            "b.content like " +
            "concat('%', :keyword, '%') or " +
            "lower(b.user.name) like" +
            " lower(concat('%', :keyword, '%')))")
    Page<Blog> searchVisibleBlogsForAuthor(@Param("published") BlogStatus published, @Param("draft") BlogStatus draft, @Param("email") String email, @Param("keyword") String keyword, Pageable pageable);
    Page<Blog> findVisibleBlogsByCategory(@Param("published") BlogStatus published, @Param("draft") BlogStatus draft, @Param("email") String email, @Param("categoryName") String categoryName, Pageable pageable);
    Page<Blog> findByCategoryNameAndBlogStatus(String categoryName, BlogStatus blogStatus, Pageable pageable);
    boolean existsByCategory_Id(UUID categoryId);
    Page<Blog> findByBlogStatus(BlogStatus blogStatus,Pageable pageable);
    Page<Blog> findByBlogStatusAndUser_Email(BlogStatus blogStatus, String email, Pageable pageable);
    boolean existsByTags_Id(UUID tagId);
    @Query("select distinct b from Blog b join b.tags t where (b.blogStatus = :published or (b.blogStatus = :draft and b.user.email = :email)) and t.name = :tagName")
    Page<Blog> findVisibleBlogsByTag(@Param("published")BlogStatus published ,@Param("draft") BlogStatus draft,@Param("email")String email,@Param("tagName")String tagName,Pageable pageable);
    Page<Blog> findByTags_NameAndBlogStatus(String tagName, BlogStatus blogStatus, Pageable pageable);
    @Query("select b from Blog b where b.blogStatus=:published or (b.blogStatus=:draft and b.user.email=:email)")
    Page<Blog> findVisibleBlogsForAuthor(@Param("published")BlogStatus published,@Param("draft")BlogStatus draft ,@Param("email") String email, Pageable pageable);
    @Query("select b from Blog b where b.blogStatus = :published and (lower(b.title) like lower(concat('%', :keyword, '%')) or b.content like concat('%', :keyword, '%') or lower(b.user.name) like lower(concat('%', :keyword, '%')))")
    Page<Blog> searchPublishedBlogs(@Param("published") BlogStatus published, @Param("keyword") String keyword, Pageable pageable);


}

package com.example.BlogApplication.repository;

import com.example.BlogApplication.entity.Blog;
import com.example.BlogApplication.entity.BlogStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
/*
Generic type
Blog: which table should repository manage
Long: its primary key
*/
public interface BlogRepository extends JpaRepository <Blog,Long>{
    Page<Blog> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrUser_NameContainingIgnoreCase(String titleKeyword,String contentKeyword,String authorKeyword, Pageable pageable);
    Page<Blog> findByFavTrue(Pageable pageable);
    Page<Blog> findByCategoryName(String categoryName, Pageable pageable);
    boolean existsByCategory_Id(Long categoryId);
    Page<Blog> findByBlogStatus(BlogStatus blogStatus,Pageable pageable);
    boolean existsByTags_Id(Long tagId);
    Page<Blog> findByTags_Name(String tagName,Pageable pageable);

}

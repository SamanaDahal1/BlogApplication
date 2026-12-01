package com.example.BlogApplication.repository;

import com.example.BlogApplication.entity.Blog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/*
Generic type
Blog: which table should repository manage
Long: its primary key
*/
public interface BlogRepository extends JpaRepository <Blog,Long>{
    Page<Blog> findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrAuthorContainingIgnoreCase(String titleKeyword,String contentKeyword,String authorKeyword,
                                                                                                        Pageable pageable);
    Page<Blog> findByFavTrue(Pageable pageable);
}

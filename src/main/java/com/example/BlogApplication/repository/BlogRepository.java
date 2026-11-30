package com.example.BlogApplication.repository;

import com.example.BlogApplication.entity.Blog;
import org.springframework.data.jpa.repository.JpaRepository;
/*
Generic type
Blog: which table should repository manage
Long: its primary key
*/
public interface BlogRepository extends JpaRepository <Blog,Long>{
}

package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.BlogRequest;
import com.example.BlogApplication.entity.Blog;
import com.example.BlogApplication.repository.BlogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class BlogService {
    private final BlogRepository blogRepository;

    public Blog createBlog(BlogRequest request){
        Blog blog = new Blog();
        blog.setTitle(request.getTitle());
        blog.setAuthor(request.getAuthor());
        blog.setContent(request.getContent());
        return blogRepository.save(blog);
    }

    public List<Blog> getAllBlogs(){
        return blogRepository.findAll();
    }
}

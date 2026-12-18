package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.CachedBlogResponse;

import com.example.BlogApplication.dto.TagResponse;
import com.example.BlogApplication.entity.Blog;
import com.example.BlogApplication.entity.BlogStatus;
import com.example.BlogApplication.exception.ResourceNotFoundException;
import com.example.BlogApplication.repository.BlogRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BlogCacheService {
    private final ModelMapper mapper;
    private final BlogRepository blogRepository;

    @Cacheable(value = "publishedBlogs", key = "#id")
    public CachedBlogResponse getPublishedBlog(UUID id) {
        Blog blog = blogRepository.findByIdAndBlogStatus(id, BlogStatus.PUBLISHED)
                .orElseThrow(() -> new ResourceNotFoundException("Blog not found: " + id));
        CachedBlogResponse cached = mapper.map(blog, CachedBlogResponse.class);
        cached.setAuthor(blog.getUser().getName());
        cached.setCategory(blog.getCategory().getName());
        cached.setTags(blog.getTags().stream()
                .map(tag -> mapper.map(tag, TagResponse.class))
                .collect(Collectors.toSet()));
        return cached;
    }
}

package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.BlogRequest;
import com.example.BlogApplication.dto.BlogResponse;
import com.example.BlogApplication.entity.Blog;
import com.example.BlogApplication.exception.ResourceNotFoundException;
import com.example.BlogApplication.repository.BlogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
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
    public Page<Blog> getALlBlogsSort(Pageable pageable){
        return blogRepository.findAll(pageable);
    }

    public Blog getBlogById(Long id)  {
        return blogRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Blog not found: "+id));
    }
    public Blog updateBlog(Long id ,BlogRequest blogRequest)  {
        Blog blog = getBlogById(id);
        blog.setTitle(blogRequest.getTitle());
        blog.setAuthor(blogRequest.getAuthor());
        blog.setContent(blogRequest.getContent());
        return blogRepository.save(blog);

    }
    public void deleteBlog(Long id){
        Blog blog=getBlogById(id);
        blogRepository.delete(blog);
    }
    public Blog markFavBlogs (Long id){
        Blog blog1 = getBlogById(id);
        blog1.setFav(true);
        return blogRepository.save(blog1);
    }
    public Blog removeFromFav(Long id){
        Blog blog=getBlogById(id);
        blog.setFav(false);
        return blogRepository.save(blog);
    }
    public Page<Blog> searchBlogs (String keyword,Pageable pageable){
        return blogRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrAuthorContainingIgnoreCase(keyword,keyword,keyword,pageable);
    }
    public Page<Blog> paginationGetFav (Pageable pageable){
        return blogRepository.findByFavTrue(pageable);
    }
    public BlogResponse response (Blog blog){
        BlogResponse blogResponse = new BlogResponse();
        blogResponse.setId(blog.getId());
        blogResponse.setTitle(blog.getTitle());
        blogResponse.setAuthor(blog.getAuthor());
        blogResponse.setContent(blog.getContent());
        blogResponse.setCreatedAt(blog.getCreatedAt());
        blogResponse.setFav(blog.isFav());
        return blogResponse;
    }



}

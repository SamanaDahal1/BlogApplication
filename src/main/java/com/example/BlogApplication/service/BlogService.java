package com.example.BlogApplication.service;

import com.example.BlogApplication.dto.BlogRequest;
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

    public List<Blog> getAllBlogs(){
        return blogRepository.findAll();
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
    public List<Blog> getFavBlogs(){
        return blogRepository.findByFavTrue();
    }
    public Blog removeFromFav(Long id){
        Blog blog=getBlogById(id);
        blog.setFav(false);
        return blogRepository.save(blog);
    }
    public List<Blog> searchBlogs (String keyword){
        return blogRepository.findByTitleContainingIgnoreCaseOrContentContainingIgnoreCaseOrAuthorContainingIgnoreCase(keyword,keyword,keyword);
    }
    public Page<Blog> getALlBlogs(Pageable pageable){
        return blogRepository.findAll(pageable);
    }
    public Page<Blog> paginationFav (Pageable pageable){
        return blogRepository.findByFavTrue(pageable);
    }



}

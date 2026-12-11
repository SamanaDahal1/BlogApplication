package com.example.BlogApplication.controller;

import com.example.BlogApplication.dto.BlogRequest;
import com.example.BlogApplication.dto.BlogResponse;
import com.example.BlogApplication.entity.BlogStatus;
import com.example.BlogApplication.service.BlogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
public class BlogController {
    private final BlogService blogService;

    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR')")
    @PostMapping
    public ResponseEntity<BlogResponse> createBlog(@Valid @RequestBody BlogRequest request){
        BlogResponse blog = blogService.createBlog(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(blog);
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping
    public ResponseEntity<Page<BlogResponse>> paginationList(@RequestParam (defaultValue = "0")int page, @RequestParam (defaultValue = "5") int size , @RequestParam(defaultValue = "createdAt") String sort, @RequestParam(defaultValue = "DESC") String direction){
        if(!direction.equalsIgnoreCase("ASC")&&(!direction.equalsIgnoreCase("DESC"))){
            throw new IllegalArgumentException("Invalid sort direction");
        }
        if(!sort.equalsIgnoreCase("author")&&(!sort.equalsIgnoreCase("title")&&(!sort.equalsIgnoreCase("createdAt")))){
            throw  new IllegalArgumentException("Invalid sort entity");
        }
        Sort sort1 = Sort.by(Sort.Direction.valueOf(direction.toUpperCase()),sort);
        Pageable pageable = PageRequest.of(page, size,sort1);
        Page<BlogResponse> blogs = blogService.getALLBlogsSort(pageable);
        return ResponseEntity.ok(blogs);
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/{id}")
    public ResponseEntity<BlogResponse> getBlogById(@PathVariable UUID id){
        BlogResponse blog = blogService.getBlogById(id);
        return ResponseEntity.ok(blog);
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR')")
    @PutMapping("/{id}")
    public ResponseEntity<BlogResponse> updateBlog(@PathVariable UUID id, @Valid @RequestBody BlogRequest request){
        BlogResponse blog = blogService.updateBlog(id,request);
        return ResponseEntity.ok(blog);
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlog(@PathVariable UUID id){
        blogService.deleteBlog(id);
        return ResponseEntity.noContent().build();
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'AUTHOR', 'USER')")
    @PutMapping("/{id}/favourite")
    public ResponseEntity<BlogResponse> markFavBlogs(@PathVariable UUID id){
        BlogResponse blog1 =blogService.markFavBlogs(id);
        return ResponseEntity.ok(blog1);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'AUTHOR', 'USER')")
    @GetMapping("/favourites")
    public ResponseEntity<Page<BlogResponse>> favPagination (@RequestParam (defaultValue = "0") int page,@RequestParam (defaultValue = "2") int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<BlogResponse> blogs = blogService.paginationGetFav(pageable);
        return ResponseEntity.ok(blogs);
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'AUTHOR', 'USER')")
    @PutMapping("/{id}/unfavourite")
    public ResponseEntity<BlogResponse> removeFromFav(@PathVariable UUID id){
        BlogResponse blog = blogService.removeFromFav(id);
        return ResponseEntity.ok(blog);
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/search")
    public ResponseEntity<Page<BlogResponse>> searchBlogs(@RequestParam String keyword,@RequestParam (defaultValue = "0")int page, @RequestParam (defaultValue = "5") int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<BlogResponse> blogs = blogService.searchBlogs(keyword,pageable);
        return ResponseEntity.ok(blogs);
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/category/{name}")
    public ResponseEntity<Page<BlogResponse>> CategoryPagination (@RequestParam (defaultValue = "0") int page,@RequestParam(defaultValue = "2") int size,@PathVariable String name){
        Pageable pageable = PageRequest.of(page,size);
        Page<BlogResponse> blog = blogService.getByCategory(name,pageable);
        return ResponseEntity.ok(blog);
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/status")
    public ResponseEntity<Page<BlogResponse>> searchByStatus(BlogStatus blogStatus,@RequestParam (defaultValue = "0") int page , @RequestParam (defaultValue = "5") int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<BlogResponse> blog = blogService.getByStatus(blogStatus,pageable);
        return ResponseEntity.ok(blog);
    }
    @PreAuthorize("hasAnyRole('USER')")
    @PutMapping("/{id}/like")
    public ResponseEntity<BlogResponse> likeBlog(@PathVariable UUID id){
        BlogResponse blogResponse = blogService.likeBlog(id);
        return ResponseEntity.ok(blogResponse);
    }

    @PreAuthorize("hasAnyRole('USER')")
    @PutMapping("/{id}/unlike")
    public ResponseEntity<BlogResponse> unlikeBlog(@PathVariable UUID id){
        BlogResponse blogResponse = blogService.unlikeBlog(id);
        return ResponseEntity.ok(blogResponse);
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/tags/{tagName}")
    public ResponseEntity<Page<BlogResponse>> getByTagName(@PathVariable String tagName,@RequestParam(defaultValue = "createdAt") String sort,@RequestParam(defaultValue = "DESC") String direction,@RequestParam (defaultValue = "0") int page , @RequestParam (defaultValue = "2") int size){
        if(!direction.equalsIgnoreCase("ASC")&&(!direction.equalsIgnoreCase("DESC"))){
            throw new IllegalArgumentException("Invalid sort direction");
        }
        if(!sort.equalsIgnoreCase("author")&&(!sort.equalsIgnoreCase("title")&&(!sort.equalsIgnoreCase("createdAt")))){
            throw  new IllegalArgumentException("Invalid sort entity");
        }
        Sort sort1 = Sort.by(Sort.Direction.valueOf(direction.toUpperCase()),sort);
        Pageable pageable = PageRequest.of(page,size,sort1);
        Page<BlogResponse> blog = blogService.getByTag(tagName,pageable);
        return ResponseEntity.ok(blog);
    }
}

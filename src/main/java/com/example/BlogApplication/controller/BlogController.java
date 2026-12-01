package com.example.BlogApplication.controller;

import com.example.BlogApplication.dto.BlogRequest;
import com.example.BlogApplication.entity.Blog;
import com.example.BlogApplication.service.BlogService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/blogs")
@RequiredArgsConstructor
public class BlogController {
    private final BlogService blogService;
    @PostMapping
    public ResponseEntity<Blog> createBlog(@Valid @RequestBody BlogRequest request){
        Blog blog = blogService.createBlog(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(blog);
    }
    @GetMapping
    public ResponseEntity<Page<Blog>> paginationList(@RequestParam (defaultValue = "0")int page, @RequestParam (defaultValue = "5") int size , @RequestParam(defaultValue = "createdAt") String sort, @RequestParam(defaultValue = "DESC") String direction){
        if(!direction.equalsIgnoreCase("ASC")&&(!direction.equalsIgnoreCase("DESC"))){
            throw new IllegalArgumentException("Invalid sort direction");
        }
        if(!sort.equalsIgnoreCase("author")&&(!sort.equalsIgnoreCase("title")&&(!sort.equalsIgnoreCase("createdAt")))){
            throw  new IllegalArgumentException("Invalid sort entity");
        }
        Sort sort1 = Sort.by(Sort.Direction.valueOf(direction.toUpperCase()),sort);
        Pageable pageable = PageRequest.of(page, size,sort1);
        Page<Blog> blogs = blogService.getALlBlogsSort(pageable);
        return ResponseEntity.ok(blogs);
    }
    @GetMapping("/{id}")
    public ResponseEntity<Blog> getBlogById(@PathVariable Long id){
        Blog blog = blogService.getBlogById(id);
        return ResponseEntity.ok(blog);
    }
    @PutMapping("/{id}")
    public ResponseEntity<Blog> updateBlog(@PathVariable Long id, @Valid @RequestBody BlogRequest request){
        Blog blog = blogService.updateBlog(id,request);
        return ResponseEntity.ok(blog);
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBlog(@PathVariable Long id){
        blogService.deleteBlog(id);
        return ResponseEntity.noContent().build();
    }
    @PutMapping("/{id}/favourite")
    public ResponseEntity<Blog> markFavBlogs(@PathVariable Long id){
        Blog blog1 =blogService.markFavBlogs(id);
        return ResponseEntity.ok(blog1);
    }
    @GetMapping("/favourites")
    public ResponseEntity<Page<Blog>> favPagination (@RequestParam (defaultValue = "0") int page,@RequestParam (defaultValue = "2") int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<Blog> blogs = blogService.paginationGetFav(pageable);
        return ResponseEntity.ok(blogs);
    }
    @PutMapping("/{id}/unfavourite")
    public ResponseEntity<Blog> removeFromFav(@PathVariable Long id){
        Blog blog = blogService.removeFromFav(id);
        return ResponseEntity.ok(blog);
    }
    @GetMapping("/search")
    public ResponseEntity<Page<Blog>> searchBlogs(@RequestParam String keyword,@RequestParam (defaultValue = "0")int page, @RequestParam (defaultValue = "5") int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<Blog> blogs = blogService.searchBlogs(keyword,pageable);
        return ResponseEntity.ok(blogs);
    }

}

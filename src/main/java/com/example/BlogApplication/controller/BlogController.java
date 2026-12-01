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

import java.util.List;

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
    public ResponseEntity<List<Blog>> getAllBlogs(){
        List<Blog> blogs = blogService.getAllBlogs();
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
    public ResponseEntity<List<Blog>> getFavBlogs(){
        List<Blog> blogs= blogService.getFavBlogs();
        return ResponseEntity.ok(blogs);
    }
    @PutMapping("/{id}/unfavourite")
    public ResponseEntity<Blog> removeFromFav(@PathVariable Long id){
        Blog blog = blogService.removeFromFav(id);
        return ResponseEntity.ok(blog);
    }
    @GetMapping("/search")
    public ResponseEntity<List<Blog>> searchBlogs(@RequestParam String keyword){
        List<Blog> blogs = blogService.searchBlogs(keyword);
        return ResponseEntity.ok(blogs);
    }
    @GetMapping("/paginated")
    public ResponseEntity<Page<Blog>> paginationList(@RequestParam int page, @RequestParam int size , @RequestParam String  sort ,@RequestParam String direction){
        if(!direction.equalsIgnoreCase("ASC")&&(!direction.equalsIgnoreCase("DESC"))){
            throw new IllegalArgumentException("Invalid sort direction");
        }
        if(!sort.equalsIgnoreCase("author")&&(!sort.equalsIgnoreCase("title")&&(!sort.equalsIgnoreCase("createdAt")))){
            throw  new IllegalArgumentException("Invalid sort entity");
        }
        Sort sort1 = Sort.by(Sort.Direction.valueOf(direction),sort);
        Pageable pageable = PageRequest.of(page, size,sort1);
        Page<Blog> blogs = blogService.getALlBlogs(pageable);
        return ResponseEntity.ok(blogs);
    }
    @GetMapping("/favourites/paginated")
    public ResponseEntity<Page<Blog>> favPagination (@RequestParam (defaultValue = "0") int page,@RequestParam (defaultValue = "2") int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<Blog> blogs = blogService.paginationFav(pageable);
        return ResponseEntity.ok(blogs);
    }
}

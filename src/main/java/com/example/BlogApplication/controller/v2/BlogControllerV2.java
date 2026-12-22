package com.example.BlogApplication.controller.v2;

import com.example.BlogApplication.dto.ApiResponse;
import com.example.BlogApplication.dto.BlogRequest;
import com.example.BlogApplication.dto.BlogResponse;
import com.example.BlogApplication.dto.v2.BlogRequestV2;
import com.example.BlogApplication.dto.v2.BlogResponseV2;
import com.example.BlogApplication.service.BlogService;
import com.example.BlogApplication.service.FileStorageService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/v2/blogs")
@RequiredArgsConstructor
public class BlogControllerV2 {
    private final BlogService blogService;
    private final FileStorageService fileStorageService;

    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BlogResponseV2>> getBlogById(@PathVariable UUID id){
        BlogResponse blog = blogService.getBlogById(id);
        BlogResponseV2 response = new BlogResponseV2();
        response.setBlogId(blog.getId());
        response.setBlogTitle(blog.getTitle());
        response.setAuthorName(blog.getAuthor());
        response.setContent(blog.getContent());
        response.setCreatedAt(blog.getCreatedAt());
        response.setFav(blog.isFav());
        response.setFavCount(blog.getFavCount());
        response.setCategory(blog.getCategory());
        response.setViews(blog.getViews());
        response.setBlogStatus(blog.getBlogStatus());
        response.setLikes(blog.getLikes());
        response.setLiked(blog.isLiked());
        response.setTags(blog.getTags());
        response.setCoverImagePath(blog.getCoverImagePath());
        return ResponseEntity.ok(ApiResponse.success("Blogs retrieved successfully",200,response));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<BlogResponseV2>>> paginationList(@RequestParam(defaultValue = "0")int page, @RequestParam (defaultValue = "5") int size , @RequestParam(defaultValue = "createdAt") String sort, @RequestParam(defaultValue = "DESC") String direction){
        if(!direction.equalsIgnoreCase("ASC")&&(!direction.equalsIgnoreCase("DESC"))){
            throw new IllegalArgumentException("Invalid sort direction");
        }
        if(!sort.equalsIgnoreCase("author")&&(!sort.equalsIgnoreCase("title")&&(!sort.equalsIgnoreCase("createdAt")))){
            throw  new IllegalArgumentException("Invalid sort entity");
        }
        Sort sort1 = Sort.by(Sort.Direction.valueOf(direction.toUpperCase()),sort);
        Pageable pageable = PageRequest.of(page, size,sort1);
        Page<BlogResponse> blogV1 = blogService.getALLBlogsSort(pageable);
        Page<BlogResponseV2>blogV2 = blogV1.map(blog->{
            BlogResponseV2 response = new BlogResponseV2();
            response.setBlogId(blog.getId());
            response.setBlogTitle(blog.getTitle());
            response.setAuthorName(blog.getAuthor());
            response.setContent(blog.getContent());
            response.setCreatedAt(blog.getCreatedAt());
            response.setFav(blog.isFav());
            response.setFavCount(blog.getFavCount());
            response.setCategory(blog.getCategory());
            response.setViews(blog.getViews());
            response.setBlogStatus(blog.getBlogStatus());
            response.setLikes(blog.getLikes());
            response.setLiked(blog.isLiked());
            response.setTags(blog.getTags());
            response.setCoverImagePath(blog.getCoverImagePath());
            return response;
        });
        return ResponseEntity.ok(ApiResponse.success("Blogs retrieved successfully",200,blogV2));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR')")
    @PostMapping
    public ResponseEntity<ApiResponse<BlogResponseV2>> createBlog(@RequestPart("blog") @Valid BlogRequestV2 request, @RequestPart(value = "image", required = false) MultipartFile image) {
        BlogRequest blogRequest = new BlogRequest();
        blogRequest.setTitle(request.getBlogTitle());
        blogRequest.setContent(request.getContent());
        blogRequest.setCategory(request.getCategory());
        blogRequest.setBlogStatus(request.getBlogStatus());
        blogRequest.setTagIds(request.getTagIds());
        String imageName = null;
        if (image != null && !image.isEmpty()) {
            imageName = fileStorageService.store(image);
        }
        BlogResponse blog = blogService.createBlog(blogRequest, imageName);
        BlogResponseV2 response = new BlogResponseV2();
        response.setBlogId(blog.getId());
        response.setBlogTitle(blog.getTitle());
        response.setAuthorName(blog.getAuthor());
        response.setContent(blog.getContent());
        response.setCreatedAt(blog.getCreatedAt());
        response.setFav(blog.isFav());
        response.setFavCount(blog.getFavCount());
        response.setCategory(blog.getCategory());
        response.setViews(blog.getViews());
        response.setBlogStatus(blog.getBlogStatus());
        response.setLikes(blog.getLikes());
        response.setLiked(blog.isLiked());
        response.setTags(blog.getTags());
        response.setCoverImagePath(blog.getCoverImagePath());
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Blog created successfully", 201, response));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR')")
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BlogResponseV2>> updateBlog(@PathVariable UUID id, @RequestPart("blog") @Valid BlogRequestV2 request, @RequestPart(value = "image", required = false) MultipartFile image) {
        BlogRequest blogRequest = new BlogRequest();
        blogRequest.setTitle(request.getBlogTitle());
        blogRequest.setContent(request.getContent());
        blogRequest.setCategory(request.getCategory());
        blogRequest.setBlogStatus(request.getBlogStatus());
        blogRequest.setTagIds(request.getTagIds());
        BlogResponse blog = blogService.updateBlog(id, blogRequest, image);
        BlogResponseV2 response = new BlogResponseV2();
        response.setBlogId(blog.getId());
        response.setBlogTitle(blog.getTitle());
        response.setAuthorName(blog.getAuthor());
        response.setContent(blog.getContent());
        response.setCreatedAt(blog.getCreatedAt());
        response.setFav(blog.isFav());
        response.setFavCount(blog.getFavCount());
        response.setCategory(blog.getCategory());
        response.setViews(blog.getViews());
        response.setBlogStatus(blog.getBlogStatus());
        response.setLikes(blog.getLikes());
        response.setLiked(blog.isLiked());
        response.setTags(blog.getTags());
        response.setCoverImagePath(blog.getCoverImagePath());
        return ResponseEntity.ok(ApiResponse.success("Blog updated successfully",200,response)
        );
    }
}

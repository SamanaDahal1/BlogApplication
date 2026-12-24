package com.example.BlogApplication.controller;

import com.example.BlogApplication.dto.ApiResponse;
import com.example.BlogApplication.dto.BlogRequest;
import com.example.BlogApplication.dto.BlogResponse;
import com.example.BlogApplication.entity.Blog;
import com.example.BlogApplication.entity.BlogStatus;
import com.example.BlogApplication.entity.IdempotencyRecord;
import com.example.BlogApplication.service.BlogService;
import com.example.BlogApplication.service.FileStorageService;
import com.example.BlogApplication.service.IdempotencyService;
import com.example.BlogApplication.service.PdfService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;


@RestController
@RequestMapping("/api/v1/blogs")
@RequiredArgsConstructor
public class BlogController {
    private final BlogService blogService;
    private final FileStorageService fileStorageService;
    private final PdfService pdfService;
    private final IdempotencyService idempotencyService;
    private final ObjectMapper objectMapper;

    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR')")
    @PostMapping
    public ResponseEntity<ApiResponse<BlogResponse>> createBlog(@RequestHeader("Idempotency-Key") String idempotencyKey, Authentication authentication, @RequestPart("blog") @Valid BlogRequest request, @RequestPart(value = "image", required = false) MultipartFile image) {
        if (idempotencyKey == null || idempotencyKey.isBlank() || idempotencyKey.length() > 255) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ApiResponse.error("Invalid Idempotency-Key.", 400, null));
        }
        String userId = authentication.getName();
        String endpoint = "/api/v1/blogs";
        String requestData;
        byte[] imageData = null;
        try {
            requestData = objectMapper.writeValueAsString(request);
            if (image != null && !image.isEmpty()) {
                imageData = image.getBytes();
            }
        }
        catch (IOException e) {
            throw new IllegalStateException("Failed to process blog request", e);
        }
        String requestHash = idempotencyService.generateRequestHash(requestData, imageData);
        Optional<IdempotencyRecord> existingRecord = idempotencyService.findExistingRecord(idempotencyKey, userId, endpoint);
        if (existingRecord.isPresent()) {
            IdempotencyRecord record = existingRecord.get();
            if (!record.getRequestHash().equals(requestHash)) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error("Idempotency key already used with different request data.", 409, null));
            }
            if ("FAILED".equals(record.getStatus())) {
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("The previous request failed. Please contact support before retrying.", 500, null));
            }
            if ("PROCESSING".equals(record.getStatus())) {
                return ResponseEntity.status(HttpStatus.CONFLICT).body(ApiResponse.error("Request is already being processed.", 409, null));
            }
            if ("COMPLETED".equals(record.getStatus())) {
                ApiResponse<BlogResponse> previousResponse = objectMapper.readValue(record.getResponseBody(), new TypeReference<ApiResponse<BlogResponse>>() {});
                return ResponseEntity.status(record.getResponseStatusCode()).body(previousResponse);
            }
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(ApiResponse.error("Unknown idempotency record status.", 500, null));
        }
        IdempotencyRecord record = idempotencyService.createRecord(idempotencyKey, userId, endpoint, requestHash);
        String imageName = null;
        if (image != null && !image.isEmpty()) {
            imageName = fileStorageService.store(image);
        }
        BlogResponse blog = blogService.createBlog(request, imageName);
        ApiResponse<BlogResponse> response = ApiResponse.success("Blog created successfully", 201, blog);
        String responseBody = objectMapper.writeValueAsString(response);
        idempotencyService.completeRecord(record, responseBody, 201);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/images/{filename}")
    public ResponseEntity<byte[]> retrieveBlogImage(@PathVariable String filename) {
        byte[] imageData = fileStorageService.retrieveImage(filename);
        MediaType contentType = filename.toLowerCase().endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(contentType).body(imageData);
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<BlogResponse>>> paginationList(@RequestParam (defaultValue = "0")int page, @RequestParam (defaultValue = "5") int size , @RequestParam(defaultValue = "createdAt") String sort, @RequestParam(defaultValue = "DESC") String direction){
        if(!direction.equalsIgnoreCase("ASC")&&(!direction.equalsIgnoreCase("DESC"))){
            throw new IllegalArgumentException("Invalid sort direction");
        }
        if(!sort.equalsIgnoreCase("author")&&(!sort.equalsIgnoreCase("title")&&(!sort.equalsIgnoreCase("createdAt")))){
            throw  new IllegalArgumentException("Invalid sort entity");
        }
        Sort sort1 = Sort.by(Sort.Direction.valueOf(direction.toUpperCase()),sort);
        Pageable pageable = PageRequest.of(page, size,sort1);
        Page<BlogResponse> blogs = blogService.getALLBlogsSort(pageable);
        return ResponseEntity.ok(ApiResponse.success("Blogs retrieved successfully",200,blogs));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<BlogResponse>> getBlogById(@PathVariable UUID id){
        BlogResponse blog = blogService.getBlogById(id);
        return ResponseEntity.ok(ApiResponse.success("Blogs retrieved successfully",200,blog));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR')")
    @PutMapping(value = "/{id}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiResponse<BlogResponse>> updateBlog(@PathVariable UUID id, @RequestPart("blog") @Valid BlogRequest request, @RequestPart(value = "image", required = false) MultipartFile image) {
        BlogResponse blog = blogService.updateBlog(id, request, image);
        return ResponseEntity.ok(ApiResponse.success("Blog updated successfully",200,blog)
        );
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteBlog(@PathVariable UUID id){
        blogService.deleteBlog(id);
        return ResponseEntity.ok(ApiResponse.success("Blog deleted successfully",200,null));
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'AUTHOR', 'USER')")
    @PutMapping("/{id}/favourite")
    public ResponseEntity<ApiResponse<BlogResponse>> markFavBlogs(@PathVariable UUID id){
        BlogResponse blog =blogService.markFavBlogs(id);
        return ResponseEntity.ok(ApiResponse.success("Blog marked as favourite successfully",200,blog));
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'AUTHOR', 'USER')")
    @GetMapping("/favourites")
    public ResponseEntity<ApiResponse<Page<BlogResponse>>> favPagination (@RequestParam (defaultValue = "0") int page,@RequestParam (defaultValue = "2") int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<BlogResponse> blog = blogService.paginationGetFav(pageable);
        return ResponseEntity.ok(ApiResponse.success("Favourite blogs retrieved successfully",200,blog));
    }
    @PreAuthorize("hasAnyRole('ADMIN', 'AUTHOR', 'USER')")
    @PutMapping("/{id}/unfavourite")
    public ResponseEntity<ApiResponse<BlogResponse>> removeFromFav(@PathVariable UUID id){
        BlogResponse blog = blogService.removeFromFav(id);
        return ResponseEntity.ok(ApiResponse.success("Removed from favourite",200,blog));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/search")
    public ResponseEntity<ApiResponse<Page<BlogResponse>>> searchBlogs(@RequestParam String keyword,@RequestParam (defaultValue = "0")int page, @RequestParam (defaultValue = "5") int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<BlogResponse> blog= blogService.searchBlogs(keyword,pageable);
        return ResponseEntity.ok(ApiResponse.success("Blogs searched successfully",200,blog));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/category/{name}")
    public ResponseEntity<ApiResponse<Page<BlogResponse>>> CategoryPagination (@RequestParam (defaultValue = "0") int page,@RequestParam(defaultValue = "2") int size,@PathVariable String name){
        Pageable pageable = PageRequest.of(page,size);
        Page<BlogResponse> blog = blogService.getByCategory(name,pageable);
        return ResponseEntity.ok(ApiResponse.success("Blogs retrieved by category successfully",200,blog));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<Page<BlogResponse>>> searchByStatus(BlogStatus blogStatus,@RequestParam (defaultValue = "0") int page , @RequestParam (defaultValue = "5") int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<BlogResponse> blog = blogService.getByStatus(blogStatus,pageable);
        return ResponseEntity.ok(ApiResponse.success("Blogs retrieved by status successfully",200,blog));
    }
    @PreAuthorize("hasRole('USER')")
    @PutMapping("/{id}/like")
    public ResponseEntity<ApiResponse<BlogResponse>> likeBlog(@PathVariable UUID id){
        BlogResponse blog = blogService.likeBlog(id);
        return ResponseEntity.ok(ApiResponse.success("Blog liked successfully",200,blog));
    }

    @PreAuthorize("hasRole('USER')")
    @PutMapping("/{id}/unlike")
    public ResponseEntity<ApiResponse<BlogResponse>> unlikeBlog(@PathVariable UUID id){
        BlogResponse blog = blogService.unlikeBlog(id);
        return ResponseEntity.ok(ApiResponse.success("Blog unliked successfully",200,blog));
    }
    @PreAuthorize("hasRole('USER')")
    @GetMapping("/liked")
    public ResponseEntity<ApiResponse<Page<BlogResponse>>> likedPagination (@RequestParam (defaultValue = "0") int page,@RequestParam (defaultValue = "2") int size){
        Pageable pageable = PageRequest.of(page,size);
        Page<BlogResponse> blog = blogService.getMyLikedBlogs(pageable);
        return ResponseEntity.ok(ApiResponse.success("Liked blogs retrieved successfully",200,blog));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/tags/{tagName}")
    public ResponseEntity<ApiResponse<Page<BlogResponse>>> getByTagName(@PathVariable String tagName,@RequestParam(defaultValue = "createdAt") String sort,@RequestParam(defaultValue = "DESC") String direction,@RequestParam (defaultValue = "0") int page , @RequestParam (defaultValue = "2") int size){
        if(!direction.equalsIgnoreCase("ASC")&&(!direction.equalsIgnoreCase("DESC"))){
            throw new IllegalArgumentException("Invalid sort direction");
        }
        if(!sort.equalsIgnoreCase("author")&&(!sort.equalsIgnoreCase("title")&&(!sort.equalsIgnoreCase("createdAt")))){
            throw  new IllegalArgumentException("Invalid sort entity");
        }
        Sort sort1 = Sort.by(Sort.Direction.valueOf(direction.toUpperCase()),sort);
        Pageable pageable = PageRequest.of(page,size,sort1);
        Page<BlogResponse> blog = blogService.getByTag(tagName,pageable);
        return ResponseEntity.ok(ApiResponse.success("Blogs retrieved by tag",200,blog));
    }

    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadPdf(@PathVariable UUID id) {
        Blog blog = blogService.getBlogForPdf(id);
        byte[] pdfBytes = pdfService.generateBlogPdf(blog);
        return ResponseEntity.ok().header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"blog-" + blog.getTitle().replaceAll("[\\\\/:*?\"<>|]", "_").replace(" ","_")+ ".pdf\"").contentType(MediaType.APPLICATION_PDF).body(pdfBytes);
    }

}

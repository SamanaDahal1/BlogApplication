package com.example.BlogApplication.controller;

import com.example.BlogApplication.dto.ApiResponse;
import com.example.BlogApplication.dto.TagRequest;
import com.example.BlogApplication.dto.TagResponse;
import com.example.BlogApplication.service.TagService;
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
@RequestMapping("/api/v1/tags")
@RequiredArgsConstructor
public class TagController {
    private final TagService tagService;
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<ApiResponse<TagResponse>> createTag (@Valid @RequestBody TagRequest request){
        TagResponse response =tagService.createTag(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Tag created successfully",201,response));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping
    public ResponseEntity<ApiResponse<Page<TagResponse>>> getAllTags(@RequestParam(defaultValue = "0")int page, @RequestParam (defaultValue = "5") int size , @RequestParam (defaultValue = "name") String sort, @RequestParam(defaultValue = "DESC") String direction){
        if(!direction.equalsIgnoreCase("ASC")&&(!direction.equalsIgnoreCase("DESC"))){
            throw new IllegalArgumentException("Invalid sort direction");
        }
        if(!sort.equalsIgnoreCase("name")){
            throw  new IllegalArgumentException("Invalid sort entity");
        }
        Sort sort1 = Sort.by(Sort.Direction.valueOf(direction.toUpperCase()),sort);
        Pageable pageable = PageRequest.of(page, size,sort1);
        Page<TagResponse> tag= tagService.getAllTags(pageable);
        return ResponseEntity.ok(ApiResponse.success("Tag retrieved successfully",200,tag));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<TagResponse>> updateTag(@PathVariable UUID id, @Valid @RequestBody TagRequest request){
        TagResponse tag = tagService.updateTag(id,request);
        return ResponseEntity.ok(ApiResponse.success("Tag updated successfully",200,tag));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteTag(@PathVariable UUID id){
        tagService.deleteTag(id);
        return ResponseEntity.ok(ApiResponse.success("Tag deleted successfully",200,null));
    }
}


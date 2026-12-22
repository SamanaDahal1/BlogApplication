package com.example.BlogApplication.controller;

import com.example.BlogApplication.dto.ApiResponse;
import com.example.BlogApplication.dto.RegisterResponse;
import com.example.BlogApplication.dto.RoleUpdateRequest;
import com.example.BlogApplication.service.FileStorageService;
import com.example.BlogApplication.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/users")
public class UserController {
    private  final UserService userService;
    private final FileStorageService fileStorageService;

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/role")
    public ResponseEntity<ApiResponse<RegisterResponse>> updateRole(@PathVariable UUID id, @Valid @RequestBody RoleUpdateRequest request){
        RegisterResponse response=userService.updateUserRole(id,request);
        return ResponseEntity.ok(ApiResponse.success("Role of user update successfully",200,response));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @PutMapping("/profile/image")
    public ResponseEntity<ApiResponse<RegisterResponse>> updateProfileImage(@RequestPart("image")MultipartFile image){
        RegisterResponse response = userService.updateProfileImage(image);
        return ResponseEntity.ok(ApiResponse.success("Profile image updated successfully",200,response));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @DeleteMapping("/profile/image")
    public ResponseEntity<ApiResponse<RegisterResponse>> deleteProfileImage(){
        RegisterResponse response = userService.deleteProfileImage();
        return ResponseEntity.ok(ApiResponse.success("Profile image deleted successfully ",200,response));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @GetMapping("/profile/image/{filename}")
    public ResponseEntity<byte[]> retrieveProfileImage(@PathVariable String filename) {
        byte[] imageData = fileStorageService.retrieveImage(filename);
        MediaType contentType = filename.toLowerCase().endsWith(".png") ? MediaType.IMAGE_PNG : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(contentType).body(imageData);
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @DeleteMapping("/me")
    public ResponseEntity<ApiResponse<Void>> deleteMyAccount(){
        userService.deleteUser(null);
        return ResponseEntity.ok(ApiResponse.success("Account deleted successfully",200,null));
    }
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteByAdmin(@PathVariable UUID id){
        userService.deleteUser(id);
        return ResponseEntity.ok(ApiResponse.success("Account deleted successfully",200,null));
    }


}

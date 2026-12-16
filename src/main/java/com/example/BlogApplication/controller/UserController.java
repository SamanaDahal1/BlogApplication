package com.example.BlogApplication.controller;

import com.example.BlogApplication.dto.ApiResponse;
import com.example.BlogApplication.dto.RegisterResponse;
import com.example.BlogApplication.dto.RoleUpdateRequest;
import com.example.BlogApplication.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.UUID;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private  final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/role")
    public ResponseEntity<ApiResponse<RegisterResponse>> updateRole(@PathVariable UUID id, @Valid @RequestBody RoleUpdateRequest request){
        RegisterResponse response=userService.updateUserRole(id,request);
        return ResponseEntity.ok(ApiResponse.success("Role of user update successfully",response));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @PutMapping("/profile/image")
    public ResponseEntity<ApiResponse<RegisterResponse>> updateProfileImage(@RequestPart("image")MultipartFile image){
        RegisterResponse response = userService.updateProfileImage(image);
        return ResponseEntity.ok(ApiResponse.success("Profile image updated successfully",response));
    }
    @PreAuthorize("hasAnyRole('ADMIN','AUTHOR','USER')")
    @DeleteMapping("/profile/image")
    public ResponseEntity<ApiResponse<RegisterResponse>> deleteProfileImage(){
        RegisterResponse response = userService.deleteProfileImage();
        return ResponseEntity.ok(ApiResponse.success("Profile image deleted successfully ",response));
    }

}

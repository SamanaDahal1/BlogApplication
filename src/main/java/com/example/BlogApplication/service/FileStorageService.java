package com.example.BlogApplication.service;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;


@Service

public class FileStorageService {
    private final Path path ;
    public FileStorageService(){
      this.path= Paths.get("uploads/blog-covers").toAbsolutePath().normalize();
        try {
            if(!Files.exists(this.path)){
                Files.createDirectories(this.path);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please upload an image");
        }
        String mimeType = file.getContentType();
        Set<String> allowedTypes = Set.of("image/jpeg", "image/png", "image/webp");
        if (mimeType == null || !allowedTypes.contains(mimeType)) {
            throw new IllegalArgumentException("Only JPEG, PNG and WebP images are allowed");
        }
        UUID fileUUID= UUID.randomUUID();
        String fileName = fileUUID.toString();
        String extension;
        if (mimeType.equals("image/jpeg")) {
            extension = ".jpg";
        }
        else if (mimeType.equals("image/png")) {
            extension = ".png";
        }
        else {
            extension = ".webp";
        }
        fileName += extension;
        Path targetLocation = this.path.resolve(fileName).normalize();
        if (!targetLocation.startsWith(this.path)) {
            throw new SecurityException("Invalid file path");
        }
        try {
            Files.copy(file.getInputStream(), targetLocation);
        }
        catch (IOException e) {
            throw new RuntimeException("Could not store the image", e);
        }
        return fileName;
    }
    public void delete (String filePath){

    }
}


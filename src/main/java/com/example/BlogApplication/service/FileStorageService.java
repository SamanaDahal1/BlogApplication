package com.example.BlogApplication.service;

import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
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
        if (file == null || file.isEmpty()) {throw new IllegalArgumentException("Please upload an image");}
        long maxSize = 5 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            throw new IllegalArgumentException("Image size must not exceed 5 MB");
        }
        String mimeType = file.getContentType();
        Set<String> allowedTypes = Set.of("image/jpeg", "image/png");
        if (mimeType == null || !allowedTypes.contains(mimeType)) {throw new IllegalArgumentException("Only JPEG and PNG images are allowed");}
        try (ImageInputStream input = ImageIO.createImageInputStream(file.getInputStream())) {
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);

            if (!readers.hasNext()) {throw new IllegalArgumentException("Invalid image file");}

            ImageReader reader = readers.next();

            try {
                reader.setInput(input);

                String actualFormat = reader.getFormatName();

                if (!actualFormat.equalsIgnoreCase("JPEG")
                        && !actualFormat.equalsIgnoreCase("PNG")) {
                    throw new IllegalArgumentException(
                            "Only JPEG and PNG images are allowed"
                    );
                }
                if ((mimeType.equals("image/jpeg")
                        && !actualFormat.equalsIgnoreCase("JPEG"))
                        || (mimeType.equals("image/png")
                        && !actualFormat.equalsIgnoreCase("PNG"))) {

                    throw new IllegalArgumentException(
                            "File content does not match its declared type"
                    );
                }

            } finally {
                reader.dispose();
            }

        } catch (IOException e) {
            throw new IllegalArgumentException(
                    "Could not read the uploaded image"
            );
        }
        UUID fileUUID = UUID.randomUUID();
        String fileName = fileUUID.toString();
        String extension;
        if (mimeType.equals("image/jpeg")) {
            extension = ".jpg";
        } else {
            extension = ".png";
        }
        fileName += extension;
        Path targetLocation = this.path.resolve(fileName).normalize();
        if (!targetLocation.startsWith(this.path)) {
            throw new SecurityException("Invalid file path");
        }
        try {
            Files.copy(file.getInputStream(), targetLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not store the image", e);
        }

        return fileName;
    }


    public void delete(String filePath) {

        if (filePath == null || filePath.isBlank()) {
            return;
        }

        // Allow only generated UUID filenames
        if (!filePath.matches(
                "^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\.(jpg|png)$")) {
            throw new SecurityException("Invalid image filename");
        }

        // Resolve and normalize the path
        Path targetLocation = this.path.resolve(filePath).normalize();

        // Prevent path traversal
        if (!targetLocation.startsWith(this.path)) {
            throw new SecurityException("Invalid file path");
        }

        // Delete the file
        try {
            Files.deleteIfExists(targetLocation);
        } catch (IOException e) {
            throw new RuntimeException("Could not delete the image", e);
        }
    }

}


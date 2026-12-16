package com.example.BlogApplication.service;

import com.example.BlogApplication.exception.ResourceNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;


@Service
public class FileStorageService {
    private final Path path ;
    private static final Logger logger = LoggerFactory.getLogger(FileStorageService.class);
    public FileStorageService(){
      this.path= Paths.get("uploads/blog-covers").toAbsolutePath().normalize();
        try {
            if(!Files.exists(this.path)){
                Files.createDirectories(this.path);
            }
        }
        catch (IOException e) {
            logger.error("Failed to create image upload directory", e);
            throw new RuntimeException(e);
        }
    }
    public String store(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            logger.warn("Image upload rejected: file is missing or empty");
            throw new IllegalArgumentException("Please upload an image");
        }
        long maxSize = 5 * 1024 * 1024;
        if (file.getSize() > maxSize) {
            logger.warn("Image upload rejected: file size {} bytes exceeds the limit " , file.getSize());
            throw new IllegalArgumentException("Image size must not exceed 5 MB");
        }
        String mimeType = file.getContentType();
        Set<String> allowedTypes = Set.of("image/jpeg", "image/png");
        if (mimeType == null || !allowedTypes.contains(mimeType)) {
            logger.warn("Image upload rejected: unsupported MIME type '{}' ",mimeType);
            throw new IllegalArgumentException("Only JPEG and PNG images are allowed");
        }
        try (ImageInputStream input = ImageIO.createImageInputStream(file.getInputStream())) {
            if (input == null) {
                logger.warn("Image upload rejected: unable to create image input stream");
                throw new IllegalArgumentException("Invalid image file");
            }
            Iterator<ImageReader> readers = ImageIO.getImageReaders(input);
            if (!readers.hasNext()) {
                logger.warn("Image upload rejected: invalid or unrecognized image file");
                throw new IllegalArgumentException("Invalid image file");
            }
            ImageReader reader = readers.next();
            try {
                reader.setInput(input);
                String actualFormat = reader.getFormatName();
                if (!actualFormat.equalsIgnoreCase("JPEG") && !actualFormat.equalsIgnoreCase("PNG")) {
                    logger.warn("Image Upload rejected: unsupported actual image format '{}' ",actualFormat);
                    throw new IllegalArgumentException("Only JPEG and PNG images are allowed");
                }
                reader.read(0);
                if ((mimeType.equals("image/jpeg") && !actualFormat.equalsIgnoreCase("JPEG")) || (mimeType.equals("image/png") && !actualFormat.equalsIgnoreCase("PNG"))) {
                    logger.warn("Image upload rejected: declared MIME type '{}' does not match actual format '{}'",mimeType,actualFormat);
                    throw new IllegalArgumentException("File content does not match its declared type");
                }
            }
            finally {
                reader.dispose();
            }
        }
        catch (IOException e) {
            logger.error("Failed to read uploaded image", e);
            throw new IllegalArgumentException("Could not read the uploaded image");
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
            logger.warn("Image upload rejected: invalid file path");
            throw new SecurityException("Invalid file path");
        }
        try(InputStream inputStream = file.getInputStream()) {
            Files.copy(inputStream, targetLocation);
        } catch (IOException e) {
            logger.error("Failed to store uploaded image",e);
            throw new RuntimeException("Could not store the image", e);
        }
        logger.info("Image uploaded successfully: filename={}", fileName);
        return fileName;
    }
    public byte[] retrieveImage(String image) {
        if (image == null || !image.matches("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\.(jpg|png)$")) {
            logger.warn("Image retrieval rejected: invalid image filename");
            throw new SecurityException("Invalid image filename");
        }
        Path targetLocation = this.path.resolve(image).normalize();
        if (!targetLocation.startsWith(this.path)) {
            logger.warn("Image retrieval rejected: invalid file path");
            throw new SecurityException("Invalid file path");
        }
        try {
            if (!Files.exists(targetLocation)) {
                logger.warn("Image retrieval failed: image not found, filename={}", image);
                throw new ResourceNotFoundException("Image not found");
            }
            if(Files.size(targetLocation)>(5 * 1024 * 1024)){
                logger.warn("Image retrieval rejected: stored file exceeds size limit, filename={}",image);
                throw new IllegalStateException("Stored image exceeds maximum allowed size");
            }
            byte[] imageData = Files.readAllBytes(targetLocation);
            logger.info("Image retrieved successfully: filename={}", image);
            return imageData;
        } catch (IOException e) {
            logger.error("Failed to read stored image: filename={}", image, e);
            throw new RuntimeException("Could not retrieve the image", e);
        }
    }
    public void delete(String filePath) {
        if (filePath == null || filePath.isBlank()) {
            return;
        }
        if (!filePath.matches("^[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}\\.(jpg|png)$")) {
            logger.warn("Image deletion rejected: invalid image filename");
            throw new SecurityException("Invalid image filename");
        }
        Path targetLocation = this.path.resolve(filePath).normalize();
        if (!targetLocation.startsWith(this.path)) {
            logger.warn("Image deletion rejected: invalid file path");
            throw new SecurityException("Invalid file path");
        }
        try {
            boolean deleted = Files.deleteIfExists(targetLocation);
            if (deleted) {
                logger.info("Image deleted successfully: filename={}", filePath);
            }
            else {
                logger.warn("Image deletion skipped: file bot fount , file name ={}",filePath);
            }
        } catch (IOException e) {
            logger.error("Failed to delete stored image", e);
            throw new RuntimeException("Could not delete the image", e);
        }
    }
}


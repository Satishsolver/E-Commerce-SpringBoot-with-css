package com.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.entity.Images;
import com.service.ImageService;

@RestController
@RequestMapping("/api/images")
public class ImageController {

    @Autowired
    private ImageService imageService;
    
    @Value("${static.resources.location}")
    private String staticResourcesLocation;

    @GetMapping("/{category}")
    public ResponseEntity<List<Images>> getImagesByCategory(@PathVariable String category) {
        return ResponseEntity.ok(imageService.getImagesByCategory(category));
    }
    
    @GetMapping("/{category}/{filename:.+}")
    public ResponseEntity<byte[]> getImageFile(
            @PathVariable String category,
            @PathVariable String filename) throws IOException {
        
        Path imagePath = Paths.get(staticResourcesLocation, "uploads", category, filename);
        byte[] imageBytes = Files.readAllBytes(imagePath);
        
        // Determine content type based on file extension
        String contentType = determineContentType(filename);
        
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(imageBytes);
    }
    
    private String determineContentType(String filename) {
        String extension = filename.substring(filename.lastIndexOf(".") + 1).toLowerCase();
        return switch (extension) {
            case "jpg", "jpeg" -> "image/jpeg";
            case "png" -> "image/png";
            case "gif" -> "image/gif";
            case "webp" -> "image/webp";
            default -> "application/octet-stream";
        };
    }
}
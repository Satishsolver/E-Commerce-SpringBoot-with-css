package com.loader;

import java.io.File;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.dao.ImagesDao;
import com.entity.Images;

@Component
public class ImageDataLoader implements CommandLineRunner {
    
    @Autowired
    ImagesDao imagesDao;
    
    @Value("${static.resources.location}")
    private String staticResourcesLocation;

    @Override
    public void run(String... args) throws Exception {
        File uploadsFolder = new File(staticResourcesLocation, "uploads");
        if (uploadsFolder.exists()) {
            // First, load all existing images from database ONCE
            Map<String, List<Images>> imagesByCategory = imagesDao.findAll().stream()
                .collect(Collectors.groupingBy(Images::getCategory));
            
            for (File categoryFolder : uploadsFolder.listFiles()) {
                if (categoryFolder.isDirectory()) {
                    String category = categoryFolder.getName();
                    
                    // Get existing images for this category
                    List<Images> existingImages = imagesByCategory.getOrDefault(category, List.of());
                    Map<String, Images> existingPaths = existingImages.stream()
                        .collect(Collectors.toMap(Images::getFilename, img -> img));
                    
                    for (File imageFile : categoryFolder.listFiles()) {
                        if (imageFile.isFile()) {
                            String fileName = imageFile.getName();
                            
                            if (!existingPaths.containsKey(fileName)) {
                                Images image = new Images();
                                image.setFilename(fileName); 
                                image.setFilepath("/uploads/" + category + "/" + fileName); 
                                image.setCategory(category);
                                imagesDao.save(image);
                            }
                        }
                    }
                }
            }
        }
    }    
}
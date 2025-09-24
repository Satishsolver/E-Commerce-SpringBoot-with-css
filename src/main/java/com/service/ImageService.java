package com.service;

import java.util.List;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.dao.ImagesDao;
import com.entity.Images;

@Service
public class ImageService {

	@Autowired
	ImagesDao imagesdao;
	
	public List<Images> getImagesByCategory(String category){
		List<Images> images = imagesdao.findByCategory(category);
		Random random = new Random();
		for(Images img : images) {
			double randomPrice;
			
			switch(category.toLowerCase()) {
			case "menswear" -> randomPrice = 500+random.nextInt(501);
			case "kidswear" -> randomPrice = 100+random.nextInt(201);
			case "electronics" -> randomPrice = 1000 + random.nextInt(2001);
			default -> randomPrice = 200 + random.nextInt(301); 
			}
			img.setPrice(Math.round(randomPrice*100.0)/100.0);
		}
		return images;
	}
	
	public void saveImage(Images images) {
		imagesdao.save(images);
	}
}

package com.dao;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.entity.Images;

@Repository
public interface ImagesDao extends JpaRepository<Images,Long>{

	List<Images> findByCategory(String category);
}

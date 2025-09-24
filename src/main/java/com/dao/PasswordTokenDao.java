package com.dao;

import org.springframework.data.jpa.repository.JpaRepository;

import com.entity.PasswordResetToken;

import jakarta.transaction.Transactional;

public interface PasswordTokenDao extends JpaRepository<PasswordResetToken, Long> {

	PasswordResetToken findByToken(String token) ;
	PasswordResetToken findByEmailAndToken(String email,String otp);
	PasswordResetToken findByEmail(String email);
	@Transactional
	void deleteByEmail(String email);
}

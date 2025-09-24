package com.dao;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.entity.Registration;

@Repository
public interface RegistrationDao extends JpaRepository<Registration, Integer> {
	Registration findByEmailAndPassword(String email, String password);
	Registration findByEmail(String email);
	Registration findByMobileno(String mobileno);	
	Registration findByEmailAndMobileno(String email, String mobileno  );
}

package com.entity;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

@Entity
public class PasswordResetToken {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	private String email;
	
	@Column(unique = true)
	private String token;
	private LocalDateTime ldt;
	
	public Long getId() {
		return id;
	}
	public void setId(Long id) {
		this.id = id;
	}
	public String getEmail() {
		return email;
	}
	public void setEmail(String email) {
		this.email = email;
	}
	public String getToken() {
		return token;
	}
	public void setToken(String token) {
		this.token = token;
	}
	public LocalDateTime getLdt() {
		return ldt;
	}
	public void setLdt(LocalDateTime ldt) {
		this.ldt = ldt;
	}
	
public PasswordResetToken() {}
    
    public PasswordResetToken(String email, String token, LocalDateTime ldt) {
        this.email = email;
        this.token = token;
        this.ldt = ldt;
    }
	@Override
	public String toString() {
		return "PasswordResetToken [id=" + id + ", email=" + email + ", token=" + token + ", ldt=" + ldt + "]";
	}
    
    
	
}

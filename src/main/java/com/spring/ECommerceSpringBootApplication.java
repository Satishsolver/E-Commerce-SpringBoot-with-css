package com.spring;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

import com.entity.Images;

@SpringBootApplication
@ComponentScan(basePackages = "com.controller,com.service,com.loader,com.security")
@EnableJpaRepositories(basePackages = "com.dao")
@EntityScan(basePackages = "com.entity")
public class ECommerceSpringBootApplication {

	public static void main(String[] args) {
		SpringApplication.run(ECommerceSpringBootApplication.class, args);

	}

}

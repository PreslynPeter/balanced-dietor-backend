package com.example.balancedDietor;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;


@SpringBootApplication
@ComponentScan(basePackages = "com.example.balancedDietor")
@EnableJpaAuditing
public class BalancedDietorApplication {

	public static void main(String[] args) {
		SpringApplication.run(BalancedDietorApplication.class, args);
	}

}

package com.app.reparation;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
public class ReparationServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReparationServiceApplication.class, args);
	}

}

package com.example.arkaproduct;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@EnableDiscoveryClient
@SpringBootApplication
public class ArkaproductApplication {

	public static void main(String[] args) {
		SpringApplication.run(ArkaproductApplication.class, args);
	}

}

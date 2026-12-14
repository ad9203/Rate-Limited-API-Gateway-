package com.gateway.ratelimiter;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class RateLimitedApiGatewayApplication {

	public static void main(String[] args) {
		SpringApplication.run(RateLimitedApiGatewayApplication.class, args);
	}

}

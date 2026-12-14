package com.gateway.ratelimiter.authentication;


import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class ApiKeyService {
	
	private final Map<String,String> apiKeys = Map.of(
            "key-client-101", "client-101",
            "key-client-102", "client-102",
            "key-client-103", "client-103"
			);
	
	public Optional<String> getClientId(String apiKey){
		return Optional.ofNullable(apiKeys.get(apiKey));
	}
}

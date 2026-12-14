package com.gateway.ratelimiter.ratelimit;

public record RateLimitResult(
		
		boolean allowed,  			// Whether the request is permitted
		int limit,		  			// Maximum requests
		int remaining,				// Requests remaining
		long resetTimeEpochSeconds, // Window reset timestamp
		long retryAfterSeconds) 	// How long to wait before retrying
{
}

/*
 	new RateLimitResult(true, 5, 2, 1797120000L, 0);
 	Means:
		- Request is allowed.
		- Maximum is five.
		- Two requests remain.
		- Window resets at the specified Unix timestamp.
		- No retry delay is necessary.
 */
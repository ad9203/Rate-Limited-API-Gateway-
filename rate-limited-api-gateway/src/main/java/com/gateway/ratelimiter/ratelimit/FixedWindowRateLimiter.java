package com.gateway.ratelimiter.ratelimit;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;




@Service
public class FixedWindowRateLimiter {
	
	private final int maxRequests ;
	private final long windowDurationMillis ;
	
	public class ClientWindow{
		
		private final long windowStart;
		private int requestCount;
		
		public ClientWindow(long windowStart, int requestCount) {
			this.requestCount = requestCount;
			this.windowStart = windowStart;
		}
	}
	
	private final ConcurrentHashMap<String, ClientWindow> clients = new ConcurrentHashMap<>();                 
	
	
	public FixedWindowRateLimiter(
			@Value("${rate-limit.max-requests}") int maxRequests,
			@Value("${rate-limit.window-duration}") long windowDurationMillis) {
		
		 if (maxRequests <= 0) {
		        throw new IllegalArgumentException(
		                "Maximum requests must be greater than zero");
		    }

		    if (windowDurationMillis <= 0) {
		        throw new IllegalArgumentException(
		                "Window duration must be greater than zero");
		    }
		
		this.maxRequests = maxRequests;
		this.windowDurationMillis = TimeUnit.SECONDS.toMillis(windowDurationMillis); 
		
	}
	
	
	public RateLimitResult checkLimit(String clientId) {
		
		long currentTime = System.currentTimeMillis();
		
		AtomicReference<RateLimitResult> result = new AtomicReference<>();
		
		clients.compute(clientId, (key,window)->{
			
			if(window == null || currentTime - window.windowStart >= windowDurationMillis) {
				
				ClientWindow newWindow = new ClientWindow(currentTime, 1);
				
				long resetTime = currentTime + windowDurationMillis;
				
				result.set(new RateLimitResult(true, maxRequests, maxRequests-1,resetTime/1000,0));
				
				return newWindow; 
			}
			
			long resetTime = window.windowStart + windowDurationMillis;
			
			if(window.requestCount < maxRequests) {
				
				window.requestCount++;
				
				result.set(new RateLimitResult(true, maxRequests,maxRequests-window.requestCount, resetTime/1000, 0));
			}
			else {
				long remainigMillis = resetTime - currentTime;
				
				long retryAfter = (remainigMillis + 999)/1000;
				
				result.set(new RateLimitResult(false, maxRequests,0,resetTime/1000,retryAfter));
			}
			
			return window;
			
		});
		
		return result.get();
		
	}
	
	@Scheduled(fixedDelay = 60_000)
	public void removeExpiredWindows() {
	    cleanupExpiredWindowsNow();
	}

	// Package-private method so the test can trigger cleanup directly
	int cleanupExpiredWindowsNow() {

	    long currentTime = System.currentTimeMillis();
	    int removed = 0;

	    for (var entry : clients.entrySet()) {

	        ClientWindow window = entry.getValue();

	        boolean expired =
	                currentTime - window.windowStart
	                >= windowDurationMillis;

	        if (expired && clients.remove(entry.getKey(), window)) {
	            removed++;
	        }
	    }

	    return removed;
	}
	
}

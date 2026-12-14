
package com.gateway.ratelimiter.ratelimit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Test;

class FixedWindowRateLimiterTest {

    @Test
    void shouldAllowOnlyFiveConcurrentRequests() throws Exception {

        // Create a limiter: 5 requests per 60 seconds
        FixedWindowRateLimiter limiter =
                new FixedWindowRateLimiter(5, 60);

        int totalRequests = 20;

        // Create 20 worker threads
        ExecutorService executor =
                Executors.newFixedThreadPool(totalRequests);

        // Tracks how many threads are ready
        CountDownLatch ready =
                new CountDownLatch(totalRequests);

        // Keeps all threads waiting until we release them
        CountDownLatch start =
                new CountDownLatch(1);

        // Counts accepted requests
        AtomicInteger allowedRequests =
                new AtomicInteger(0);

        List<Future<?>> futures = new ArrayList<>();

        try {
            for (int i = 0; i < totalRequests; i++) {

                Future<?> future = executor.submit(() -> {

                    ready.countDown();

                    // Wait until all threads are ready
                    start.await();

                    RateLimitResult result =
                            limiter.checkLimit("client-1");

                    if (result.allowed()) {
                        allowedRequests.incrementAndGet();
                    }

                    return null;
                });

                futures.add(future);
            }

            // Wait until all 20 threads are ready
            ready.await();

            // Release all threads together
            start.countDown();

            // Wait for all tasks to finish
            for (Future<?> future : futures) {
                future.get();
            }

            // Exactly 5 requests should be accepted
            assertEquals(5, allowedRequests.get());

        } finally {
            executor.shutdownNow();
        }
    }
    
    @Test
    void shouldRemoveExpiredClientWindows() throws InterruptedException {

        // Window duration is only 1 second for this test
        FixedWindowRateLimiter limiter =
                new FixedWindowRateLimiter(5, 1);

        // Create an entry for this client
        limiter.checkLimit("client-1");

        // Wait until the window expires
        Thread.sleep(1100);

        // Manually trigger cleanup
        int removed = limiter.cleanupExpiredWindowsNow();

        assertEquals(1, removed);
    }
    
    @Test
    void shouldRejectZeroMaximumRequests() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new FixedWindowRateLimiter(0, 60)
        );
    }

    @Test
    void shouldRejectNegativeWindowDuration() {

        assertThrows(
                IllegalArgumentException.class,
                () -> new FixedWindowRateLimiter(5, -10)
        );
    }
}

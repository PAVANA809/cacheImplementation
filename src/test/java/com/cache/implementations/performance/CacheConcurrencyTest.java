package com.cache.implementations.performance;

import com.cache.implementations.core.Cache;
import com.cache.implementations.lru.LRUCache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.*;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Cache Concurrency Tests")
class CacheConcurrencyTest {
    
    private Cache<Integer, String> cache;
    
    @BeforeEach
    void setUp() {
        cache = new LRUCache<>(1000);
    }
    
    @Test
    @DisplayName("Should handle concurrent reads and writes")
    void testConcurrentAccess() throws InterruptedException {
        int numThreads = 10;
        int operationsPerThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);
        List<Exception> exceptions = Collections.synchronizedList(new ArrayList<>());
        
        for (int i = 0; i < numThreads; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < operationsPerThread; j++) {
                        if (j % 2 == 0) {
                            cache.put(threadId * operationsPerThread + j, "value" + j);
                        } else {
                            cache.get(threadId * operationsPerThread + j);
                        }
                    }
                } catch (Exception e) {
                    exceptions.add(e);
                } finally {
                    latch.countDown();
                }
            });
        }
        
        assertTrue(latch.await(30, TimeUnit.SECONDS));
        executor.shutdown();
        
        assertTrue(exceptions.isEmpty(), "No exceptions should occur during concurrent access");
        assertTrue(cache.size() <= 1000, "Cache size should not exceed capacity");
    }
    
    @Test
    @DisplayName("Should maintain consistency under concurrent modification")
    void testConsistency() throws InterruptedException {
        int numIterations = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(2);
        
        // Writer thread
        Future<?> writer = executor.submit(() -> {
            for (int i = 0; i < numIterations; i++) {
                cache.put(i, "value" + i);
            }
        });
        
        // Reader thread
        Future<?> reader = executor.submit(() -> {
            for (int i = 0; i < numIterations; i++) {
                String value = cache.get(i);
                if (value != null) {
                    assertEquals("value" + i, value);
                }
            }
        });
        
        assertDoesNotThrow(() -> {
            writer.get(10, TimeUnit.SECONDS);
            reader.get(10, TimeUnit.SECONDS);
        });
        
        executor.shutdown();
    }
}

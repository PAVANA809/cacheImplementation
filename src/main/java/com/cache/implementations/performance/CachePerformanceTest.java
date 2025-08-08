package com.cache.implementations.performance;

import com.cache.implementations.core.Cache;
import com.cache.implementations.fifo.FIFOCache;
import com.cache.implementations.lfu.LFUCache;
import com.cache.implementations.lru.LRUCache;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

/**
 * Performance benchmark for different cache implementations
 */
public class CachePerformanceTest {
    
    private static final int CACHE_SIZE = 1000;
    private static final int NUM_OPERATIONS = 100000;
    private static final int NUM_THREADS = 4;
    
    public static void main(String[] args) {
        System.out.println("=== Cache Performance Benchmark ===\n");
        
        benchmarkCache("LRU Cache", new LRUCache<>(CACHE_SIZE));
        benchmarkCache("LFU Cache", new LFUCache<>(CACHE_SIZE));
        benchmarkCache("FIFO Cache", new FIFOCache<>(CACHE_SIZE));
        
        System.out.println("=== Concurrent Performance Test ===\n");
        
        concurrentBenchmark("LRU Cache (Concurrent)", new LRUCache<>(CACHE_SIZE));
        
        System.out.println("=== Benchmark Complete ===");
    }
    
    private static void benchmarkCache(String name, Cache<Integer, String> cache) {
        System.out.println("Benchmarking: " + name);
        
        Random random = new Random(42); // Fixed seed for consistency
        
        // Warmup
        for (int i = 0; i < 1000; i++) {
            cache.put(i, "value" + i);
            cache.get(i);
        }
        cache.clear();
        
        long startTime = System.nanoTime();
        
        // Mixed workload: 70% reads, 30% writes
        for (int i = 0; i < NUM_OPERATIONS; i++) {
            if (random.nextDouble() < 0.7) {
                // Read operation
                cache.get(random.nextInt(CACHE_SIZE * 2));
            } else {
                // Write operation
                cache.put(random.nextInt(CACHE_SIZE * 2), "value" + i);
            }
        }
        
        long endTime = System.nanoTime();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        System.out.println("Operations: " + NUM_OPERATIONS);
        System.out.println("Duration: " + durationMs + " ms");
        System.out.println("Ops/sec: " + (NUM_OPERATIONS * 1000L / durationMs));
        System.out.println("Final size: " + cache.size());
        System.out.println("Stats: " + cache.getStats());
        System.out.println();
    }
    
    private static void concurrentBenchmark(String name, Cache<Integer, String> cache) {
        System.out.println("Benchmarking: " + name);
        
        ExecutorService executor = Executors.newFixedThreadPool(NUM_THREADS);
        
        long startTime = System.nanoTime();
        
        for (int t = 0; t < NUM_THREADS; t++) {
            final int threadId = t;
            executor.submit(() -> {
                Random random = new Random(42 + threadId);
                int opsPerThread = NUM_OPERATIONS / NUM_THREADS;
                
                for (int i = 0; i < opsPerThread; i++) {
                    if (random.nextDouble() < 0.7) {
                        cache.get(random.nextInt(CACHE_SIZE * 2));
                    } else {
                        cache.put(random.nextInt(CACHE_SIZE * 2), "value" + threadId + "_" + i);
                    }
                }
            });
        }
        
        executor.shutdown();
        try {
            executor.awaitTermination(30, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        long endTime = System.nanoTime();
        long durationMs = TimeUnit.NANOSECONDS.toMillis(endTime - startTime);
        
        System.out.println("Threads: " + NUM_THREADS);
        System.out.println("Operations: " + NUM_OPERATIONS);
        System.out.println("Duration: " + durationMs + " ms");
        System.out.println("Ops/sec: " + (NUM_OPERATIONS * 1000L / durationMs));
        System.out.println("Final size: " + cache.size());
        System.out.println("Stats: " + cache.getStats());
        System.out.println();
    }
}

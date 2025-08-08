package com.cache.implementations;

import com.cache.implementations.core.Cache;
import com.cache.implementations.fifo.FIFOCache;
import com.cache.implementations.lfu.LFUCache;
import com.cache.implementations.lru.LRUCache;
import com.cache.implementations.ttl.TTLCache;
import com.cache.implementations.writeback.WriteBackCache;
import com.cache.implementations.writethrough.WriteThroughCache;

/**
 * Demo class showcasing different cache implementations
 */
public class CacheDemo {
    
    public static void main(String[] args) {
        System.out.println("=== Cache Implementations Demo ===\n");
        
        demoLRUCache();
        demoLFUCache();
        demoFIFOCache();
        demoTTLCache();
        demoWriteThroughCache();
        demoWriteBackCache();
        
        System.out.println("=== Demo Complete ===");
    }
    
    private static void demoLRUCache() {
        System.out.println("--- LRU Cache Demo ---");
        Cache<String, String> lruCache = new LRUCache<>(3);
        
        lruCache.put("A", "Value A");
        lruCache.put("B", "Value B");
        lruCache.put("C", "Value C");
        
        System.out.println("After adding A, B, C:");
        printCacheState(lruCache);
        
        lruCache.get("A"); // Make A recently used
        lruCache.put("D", "Value D"); // Should evict B
        
        System.out.println("After accessing A and adding D:");
        printCacheState(lruCache);
        System.out.println();
    }
    
    private static void demoLFUCache() {
        System.out.println("--- LFU Cache Demo ---");
        Cache<String, String> lfuCache = new LFUCache<>(3);
        
        lfuCache.put("A", "Value A");
        lfuCache.put("B", "Value B");
        lfuCache.put("C", "Value C");
        
        // Access A multiple times to increase its frequency
        lfuCache.get("A");
        lfuCache.get("A");
        lfuCache.get("B");
        
        lfuCache.put("D", "Value D"); // Should evict C (least frequently used)
        
        System.out.println("After accessing A twice, B once, and adding D:");
        printCacheState(lfuCache);
        System.out.println();
    }
    
    private static void demoFIFOCache() {
        System.out.println("--- FIFO Cache Demo ---");
        Cache<String, String> fifoCache = new FIFOCache<>(3);
        
        fifoCache.put("A", "Value A");
        fifoCache.put("B", "Value B");
        fifoCache.put("C", "Value C");
        fifoCache.put("D", "Value D"); // Should evict A (first in)
        
        System.out.println("After adding A, B, C, D:");
        printCacheState(fifoCache);
        System.out.println();
    }
    
    private static void demoTTLCache() {
        System.out.println("--- TTL Cache Demo ---");
        TTLCache<String, String> ttlCache = new TTLCache<>(2000); // 2 seconds TTL
        
        ttlCache.put("A", "Value A");
        ttlCache.put("B", "Value B", 5000); // Custom 5 seconds TTL
        
        System.out.println("After adding A (2s TTL) and B (5s TTL):");
        printCacheState(ttlCache);
        
        try {
            Thread.sleep(3000); // Wait 3 seconds
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        System.out.println("After 3 seconds (A should be expired):");
        printCacheState(ttlCache);
        
        ttlCache.shutdown();
        System.out.println();
    }
    
    private static void demoWriteThroughCache() {
        System.out.println("--- Write-Through Cache Demo ---");
        WriteThroughCache.InMemoryDataStore<String, String> dataStore = 
            new WriteThroughCache.InMemoryDataStore<>();
        Cache<String, String> writeThrough = new WriteThroughCache<>(dataStore);
        
        writeThrough.put("A", "Value A");
        writeThrough.put("B", "Value B");
        
        System.out.println("After adding A and B:");
        printCacheState(writeThrough);
        System.out.println("Data store size: " + dataStore.size());
        System.out.println();
    }
    
    private static void demoWriteBackCache() {
        System.out.println("--- Write-Back Cache Demo ---");
        WriteThroughCache.InMemoryDataStore<String, String> dataStore = 
            new WriteThroughCache.InMemoryDataStore<>();
        WriteBackCache<String, String> writeBack = new WriteBackCache<>(dataStore, 1000);
        
        writeBack.put("A", "Value A");
        writeBack.put("B", "Value B");
        
        System.out.println("After adding A and B:");
        printCacheState(writeBack);
        System.out.println("Dirty entries: " + writeBack.getDirtyCount());
        System.out.println("Data store size before flush: " + dataStore.size());
        
        writeBack.flush();
        System.out.println("Data store size after flush: " + dataStore.size());
        
        writeBack.shutdown();
        System.out.println();
    }
    
    private static void printCacheState(Cache<String, String> cache) {
        System.out.println("Cache size: " + cache.size());
        System.out.println("Contains A: " + cache.containsKey("A"));
        System.out.println("Contains B: " + cache.containsKey("B"));
        System.out.println("Contains C: " + cache.containsKey("C"));
        System.out.println("Contains D: " + cache.containsKey("D"));
        System.out.println("Stats: " + cache.getStats());
    }
}

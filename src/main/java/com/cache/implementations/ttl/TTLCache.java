package com.cache.implementations.ttl;

import com.cache.implementations.core.Cache;
import com.cache.implementations.core.CacheStats;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * TTL (Time To Live) Cache Implementation
 * Entries expire after a specified time period
 * 
 * @param <K> Key type
 * @param <V> Value type
 */
public class TTLCache<K, V> implements Cache<K, V> {
    
    private final ConcurrentHashMap<K, CacheEntry<V>> cache;
    private final long defaultTtlMillis;
    private final ScheduledExecutorService cleanupExecutor;
    private final CacheStats stats;
    
    private static class CacheEntry<V> {
        final V value;
        final long expirationTime;
        
        CacheEntry(V value, long ttlMillis) {
            this.value = value;
            this.expirationTime = System.currentTimeMillis() + ttlMillis;
        }
        
        boolean isExpired() {
            return System.currentTimeMillis() > expirationTime;
        }
    }
    
    public TTLCache(long defaultTtlMillis) {
        this(defaultTtlMillis, 60); // Default cleanup every 60 seconds
    }
    
    public TTLCache(long defaultTtlMillis, long cleanupIntervalSeconds) {
        if (defaultTtlMillis <= 0) {
            throw new IllegalArgumentException("TTL must be positive");
        }
        
        this.defaultTtlMillis = defaultTtlMillis;
        this.cache = new ConcurrentHashMap<>();
        this.stats = new CacheStats();
        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "TTLCache-Cleanup");
            t.setDaemon(true);
            return t;
        });
        
        // Schedule periodic cleanup
        cleanupExecutor.scheduleAtFixedRate(
            this::cleanupExpiredEntries, 
            cleanupIntervalSeconds, 
            cleanupIntervalSeconds, 
            TimeUnit.SECONDS
        );
    }
    
    @Override
    public void put(K key, V value) {
        put(key, value, defaultTtlMillis);
    }
    
    /**
     * Put with custom TTL
     */
    public void put(K key, V value, long ttlMillis) {
        stats.recordPut();
        cache.put(key, new CacheEntry<>(value, ttlMillis));
    }
    
    @Override
    public V get(K key) {
        CacheEntry<V> entry = cache.get(key);
        if (entry == null) {
            stats.recordMiss();
            return null;
        }
        
        if (entry.isExpired()) {
            cache.remove(key);
            stats.recordMiss();
            stats.recordEviction();
            return null;
        }
        
        stats.recordHit();
        return entry.value;
    }
    
    @Override
    public V remove(K key) {
        CacheEntry<V> entry = cache.remove(key);
        return entry != null ? entry.value : null;
    }
    
    @Override
    public boolean containsKey(K key) {
        CacheEntry<V> entry = cache.get(key);
        if (entry != null && entry.isExpired()) {
            cache.remove(key);
            stats.recordEviction();
            return false;
        }
        return entry != null;
    }
    
    @Override
    public int size() {
        cleanupExpiredEntries();
        return cache.size();
    }
    
    @Override
    public void clear() {
        cache.clear();
        stats.reset();
    }
    
    @Override
    public boolean isEmpty() {
        cleanupExpiredEntries();
        return cache.isEmpty();
    }
    
    @Override
    public CacheStats getStats() {
        return stats;
    }
    
    /**
     * Clean up expired entries
     */
    public void cleanupExpiredEntries() {
        long currentTime = System.currentTimeMillis();
        cache.entrySet().removeIf(entry -> {
            boolean expired = entry.getValue().expirationTime < currentTime;
            if (expired) {
                stats.recordEviction();
            }
            return expired;
        });
    }
    
    /**
     * Get remaining TTL for a key in milliseconds
     */
    public long getRemainingTTL(K key) {
        CacheEntry<V> entry = cache.get(key);
        if (entry == null) {
            return -1;
        }
        
        long remaining = entry.expirationTime - System.currentTimeMillis();
        return remaining > 0 ? remaining : 0;
    }
    
    /**
     * Shutdown the cleanup executor
     */
    public void shutdown() {
        cleanupExecutor.shutdown();
        try {
            if (!cleanupExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                cleanupExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            cleanupExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}

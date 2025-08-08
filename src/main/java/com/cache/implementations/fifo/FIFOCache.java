package com.cache.implementations.fifo;

import com.cache.implementations.core.Cache;
import com.cache.implementations.core.CacheStats;

import java.util.HashMap;
import java.util.LinkedList;
import java.util.Map;
import java.util.Queue;

/**
 * FIFO (First In First Out) Cache Implementation
 * Evicts the oldest entry when capacity is reached
 * 
 * @param <K> Key type
 * @param <V> Value type
 */
public class FIFOCache<K, V> implements Cache<K, V> {
    
    private final int capacity;
    private final Map<K, V> cache;
    private final Queue<K> insertionOrder;
    private final CacheStats stats;
    
    public FIFOCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        
        this.capacity = capacity;
        this.cache = new HashMap<>();
        this.insertionOrder = new LinkedList<>();
        this.stats = new CacheStats();
    }
    
    @Override
    public void put(K key, V value) {
        stats.recordPut();
        
        if (cache.containsKey(key)) {
            // Update existing key (don't change insertion order)
            cache.put(key, value);
        } else {
            // Add new key
            if (cache.size() >= capacity) {
                // Remove oldest entry
                K oldestKey = insertionOrder.poll();
                if (oldestKey != null) {
                    cache.remove(oldestKey);
                    stats.recordEviction();
                }
            }
            
            cache.put(key, value);
            insertionOrder.offer(key);
        }
    }
    
    @Override
    public V get(K key) {
        V value = cache.get(key);
        if (value == null) {
            stats.recordMiss();
        } else {
            stats.recordHit();
        }
        return value;
    }
    
    @Override
    public V remove(K key) {
        V value = cache.remove(key);
        if (value != null) {
            insertionOrder.remove(key);
        }
        return value;
    }
    
    @Override
    public boolean containsKey(K key) {
        return cache.containsKey(key);
    }
    
    @Override
    public int size() {
        return cache.size();
    }
    
    @Override
    public void clear() {
        cache.clear();
        insertionOrder.clear();
        stats.reset();
    }
    
    @Override
    public boolean isEmpty() {
        return cache.isEmpty();
    }
    
    @Override
    public CacheStats getStats() {
        return stats;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    /**
     * Get the oldest key in the cache
     */
    public K getOldestKey() {
        return insertionOrder.peek();
    }
}

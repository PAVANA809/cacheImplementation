package com.cache.implementations.lfu;

import com.cache.implementations.core.Cache;
import com.cache.implementations.core.CacheStats;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.Map;

/**
 * LFU (Least Frequently Used) Cache Implementation
 * Uses HashMap + LinkedHashSet for frequency tracking
 * 
 * @param <K> Key type
 * @param <V> Value type
 */
public class LFUCache<K, V> implements Cache<K, V> {
    
    private final int capacity;
    private final Map<K, V> values;
    private final Map<K, Integer> frequencies;
    private final Map<Integer, LinkedHashSet<K>> frequencyGroups;
    private int minFrequency;
    private final CacheStats stats;
    
    public LFUCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        
        this.capacity = capacity;
        this.values = new HashMap<>();
        this.frequencies = new HashMap<>();
        this.frequencyGroups = new HashMap<>();
        this.minFrequency = 0;
        this.stats = new CacheStats();
    }
    
    @Override
    public void put(K key, V value) {
        stats.recordPut();
        
        if (values.containsKey(key)) {
            // Update existing key
            values.put(key, value);
            increaseFrequency(key);
        } else {
            // Add new key
            if (values.size() >= capacity) {
                evictLFU();
            }
            
            values.put(key, value);
            frequencies.put(key, 1);
            frequencyGroups.computeIfAbsent(1, k -> new LinkedHashSet<>()).add(key);
            minFrequency = 1;
        }
    }
    
    @Override
    public V get(K key) {
        if (!values.containsKey(key)) {
            stats.recordMiss();
            return null;
        }
        
        stats.recordHit();
        increaseFrequency(key);
        return values.get(key);
    }
    
    @Override
    public V remove(K key) {
        if (!values.containsKey(key)) {
            return null;
        }
        
        V value = values.remove(key);
        int frequency = frequencies.remove(key);
        
        LinkedHashSet<K> group = frequencyGroups.get(frequency);
        group.remove(key);
        
        if (group.isEmpty() && frequency == minFrequency) {
            updateMinFrequency();
        }
        
        return value;
    }
    
    @Override
    public boolean containsKey(K key) {
        return values.containsKey(key);
    }
    
    @Override
    public int size() {
        return values.size();
    }
    
    @Override
    public void clear() {
        values.clear();
        frequencies.clear();
        frequencyGroups.clear();
        minFrequency = 0;
        stats.reset();
    }
    
    @Override
    public boolean isEmpty() {
        return values.isEmpty();
    }
    
    @Override
    public CacheStats getStats() {
        return stats;
    }
    
    public int getCapacity() {
        return capacity;
    }
    
    // Helper methods
    
    private void increaseFrequency(K key) {
        int currentFreq = frequencies.get(key);
        int newFreq = currentFreq + 1;
        
        // Remove from current frequency group
        LinkedHashSet<K> currentGroup = frequencyGroups.get(currentFreq);
        currentGroup.remove(key);
        
        // Update min frequency if needed
        if (currentGroup.isEmpty() && currentFreq == minFrequency) {
            minFrequency++;
        }
        
        // Add to new frequency group
        frequencies.put(key, newFreq);
        frequencyGroups.computeIfAbsent(newFreq, k -> new LinkedHashSet<>()).add(key);
    }
    
    private void evictLFU() {
        LinkedHashSet<K> minFreqGroup = frequencyGroups.get(minFrequency);
        K evictKey = minFreqGroup.iterator().next();
        
        // Remove the LFU key
        remove(evictKey);
        stats.recordEviction();
    }
    
    private void updateMinFrequency() {
        minFrequency = frequencyGroups.keySet().stream()
                .mapToInt(Integer::intValue)
                .min()
                .orElse(0);
    }
}

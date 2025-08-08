package com.cache.implementations.writethrough;

import com.cache.implementations.core.Cache;
import com.cache.implementations.core.CacheStats;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Write-Through Cache Implementation
 * All writes go through to the underlying data store
 * 
 * @param <K> Key type
 * @param <V> Value type
 */
public class WriteThroughCache<K, V> implements Cache<K, V> {
    
    private final Map<K, V> cache;
    private final DataStore<K, V> dataStore;
    private final CacheStats stats;
    
    /**
     * Interface for the underlying data store
     */
    public interface DataStore<K, V> {
        V load(K key);
        void store(K key, V value);
        void delete(K key);
        boolean contains(K key);
    }
    
    /**
     * Simple in-memory implementation of DataStore for demo purposes
     */
    public static class InMemoryDataStore<K, V> implements DataStore<K, V> {
        private final Map<K, V> storage = new HashMap<>();
        
        @Override
        public V load(K key) {
            return storage.get(key);
        }
        
        @Override
        public void store(K key, V value) {
            storage.put(key, value);
        }
        
        @Override
        public void delete(K key) {
            storage.remove(key);
        }
        
        @Override
        public boolean contains(K key) {
            return storage.containsKey(key);
        }
        
        public int size() {
            return storage.size();
        }
        
        public void clear() {
            storage.clear();
        }
    }
    
    public WriteThroughCache(DataStore<K, V> dataStore) {
        this.cache = new HashMap<>();
        this.dataStore = dataStore;
        this.stats = new CacheStats();
    }
    
    @Override
    public void put(K key, V value) {
        stats.recordPut();
        
        // Write to data store first
        dataStore.store(key, value);
        
        // Then update cache
        cache.put(key, value);
    }
    
    @Override
    public V get(K key) {
        // Try cache first
        V value = cache.get(key);
        if (value != null) {
            stats.recordHit();
            return value;
        }
        
        // Cache miss - load from data store
        value = dataStore.load(key);
        if (value != null) {
            cache.put(key, value);
        }
        
        stats.recordMiss();
        return value;
    }
    
    @Override
    public V remove(K key) {
        // Remove from data store first
        dataStore.delete(key);
        
        // Then remove from cache
        return cache.remove(key);
    }
    
    @Override
    public boolean containsKey(K key) {
        // Check cache first, then data store
        return cache.containsKey(key) || dataStore.contains(key);
    }
    
    @Override
    public int size() {
        return cache.size();
    }
    
    @Override
    public void clear() {
        cache.clear();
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
    
    /**
     * Load data from store into cache
     */
    public void preload(K key) {
        V value = dataStore.load(key);
        if (value != null) {
            cache.put(key, value);
        }
    }
    
    /**
     * Force refresh cache from data store
     */
    public V refresh(K key) {
        V value = dataStore.load(key);
        if (value != null) {
            cache.put(key, value);
        } else {
            cache.remove(key);
        }
        return value;
    }
    
    public DataStore<K, V> getDataStore() {
        return dataStore;
    }
}

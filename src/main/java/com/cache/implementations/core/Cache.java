package com.cache.implementations.core;

/**
 * Base interface for all cache implementations
 * 
 * @param <K> Key type
 * @param <V> Value type
 */
public interface Cache<K, V> {
    
    /**
     * Stores a key-value pair in the cache
     * 
     * @param key the key
     * @param value the value
     */
    void put(K key, V value);
    
    /**
     * Retrieves a value by key
     * 
     * @param key the key
     * @return the value or null if not found
     */
    V get(K key);
    
    /**
     * Removes a key-value pair from the cache
     * 
     * @param key the key to remove
     * @return the removed value or null if not found
     */
    V remove(K key);
    
    /**
     * Checks if the cache contains a key
     * 
     * @param key the key to check
     * @return true if the key exists
     */
    boolean containsKey(K key);
    
    /**
     * Returns the current size of the cache
     * 
     * @return the number of entries in the cache
     */
    int size();
    
    /**
     * Clears all entries from the cache
     */
    void clear();
    
    /**
     * Checks if the cache is empty
     * 
     * @return true if the cache has no entries
     */
    boolean isEmpty();
    
    /**
     * Returns cache statistics (optional)
     * 
     * @return cache statistics
     */
    default CacheStats getStats() {
        return new CacheStats();
    }
}

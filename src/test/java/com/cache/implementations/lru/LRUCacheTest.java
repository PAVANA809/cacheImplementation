package com.cache.implementations.lru;

import com.cache.implementations.core.Cache;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("LRU Cache Tests")
class LRUCacheTest {
    
    private Cache<String, String> cache;
    
    @BeforeEach
    void setUp() {
        cache = new LRUCache<>(3);
    }
    
    @Test
    @DisplayName("Should store and retrieve values")
    void testBasicOperations() {
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals(2, cache.size());
    }
    
    @Test
    @DisplayName("Should evict least recently used item when capacity exceeded")
    void testLRUEviction() {
        cache.put("A", "1");
        cache.put("B", "2");
        cache.put("C", "3");
        cache.put("D", "4"); // Should evict A
        
        assertNull(cache.get("A"));
        assertEquals("2", cache.get("B"));
        assertEquals("3", cache.get("C"));
        assertEquals("4", cache.get("D"));
        assertEquals(3, cache.size());
    }
    
    @Test
    @DisplayName("Should update LRU order on access")
    void testLRUOrderUpdate() {
        cache.put("A", "1");
        cache.put("B", "2");
        cache.put("C", "3");
        
        cache.get("A"); // Make A most recently used
        cache.put("D", "4"); // Should evict B (least recently used)
        
        assertEquals("1", cache.get("A"));
        assertNull(cache.get("B"));
        assertEquals("3", cache.get("C"));
        assertEquals("4", cache.get("D"));
    }
    
    @Test
    @DisplayName("Should update existing keys without changing capacity")
    void testUpdateExistingKey() {
        cache.put("A", "1");
        cache.put("B", "2");
        cache.put("C", "3");
        
        cache.put("B", "updated"); // Update existing key
        
        assertEquals(3, cache.size());
        assertEquals("updated", cache.get("B"));
    }
    
    @Test
    @DisplayName("Should handle remove operations")
    void testRemove() {
        cache.put("A", "1");
        cache.put("B", "2");
        
        assertEquals("1", cache.remove("A"));
        assertNull(cache.get("A"));
        assertEquals(1, cache.size());
        
        assertNull(cache.remove("nonexistent"));
    }
    
    @Test
    @DisplayName("Should clear all entries")
    void testClear() {
        cache.put("A", "1");
        cache.put("B", "2");
        
        cache.clear();
        
        assertEquals(0, cache.size());
        assertTrue(cache.isEmpty());
        assertNull(cache.get("A"));
    }
    
    @Test
    @DisplayName("Should track statistics")
    void testStatistics() {
        cache.put("A", "1");
        cache.get("A"); // Hit
        cache.get("B"); // Miss
        
        assertEquals(1, cache.getStats().getHits());
        assertEquals(1, cache.getStats().getMisses());
        assertEquals(0.5, cache.getStats().getHitRate(), 0.01);
    }
    
    @Test
    @DisplayName("Should throw exception for invalid capacity")
    void testInvalidCapacity() {
        assertThrows(IllegalArgumentException.class, () -> new LRUCache<String, String>(0));
        assertThrows(IllegalArgumentException.class, () -> new LRUCache<String, String>(-1));
    }
}

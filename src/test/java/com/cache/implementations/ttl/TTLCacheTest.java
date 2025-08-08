package com.cache.implementations.ttl;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.AfterEach;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TTL Cache Tests")
class TTLCacheTest {
    
    private TTLCache<String, String> cache;
    
    @BeforeEach
    void setUp() {
        cache = new TTLCache<>(1000); // 1 second default TTL
    }
    
    @AfterEach
    void tearDown() {
        if (cache != null) {
            cache.shutdown();
        }
    }
    
    @Test
    @DisplayName("Should store and retrieve values within TTL")
    void testBasicOperations() {
        cache.put("key1", "value1");
        cache.put("key2", "value2");
        
        assertEquals("value1", cache.get("key1"));
        assertEquals("value2", cache.get("key2"));
        assertEquals(2, cache.size());
    }
    
    @Test
    @DisplayName("Should expire entries after TTL")
    void testExpiration() throws InterruptedException {
        cache.put("A", "1");
        assertEquals("1", cache.get("A"));
        
        Thread.sleep(1100); // Wait for expiration
        
        assertNull(cache.get("A"));
        assertEquals(0, cache.size());
    }
    
    @Test
    @DisplayName("Should support custom TTL per entry")
    void testCustomTTL() throws InterruptedException {
        cache.put("short", "value", 500);  // 0.5 second TTL
        cache.put("long", "value", 2000);  // 2 second TTL
        
        Thread.sleep(600); // Wait 0.6 seconds
        
        assertNull(cache.get("short")); // Should be expired
        assertEquals("value", cache.get("long")); // Should still exist
    }
    
    @Test
    @DisplayName("Should cleanup expired entries")
    void testCleanup() throws InterruptedException {
        cache.put("A", "1", 500);
        cache.put("B", "2", 1500);
        
        assertEquals(2, cache.size());
        
        Thread.sleep(600);
        cache.cleanupExpiredEntries();
        
        assertEquals(1, cache.size());
        assertTrue(cache.containsKey("B"));
        assertFalse(cache.containsKey("A"));
    }
    
    @Test
    @DisplayName("Should return remaining TTL")
    void testRemainingTTL() throws InterruptedException {
        cache.put("A", "1", 1000);
        
        long remaining = cache.getRemainingTTL("A");
        assertTrue(remaining > 0 && remaining <= 1000);
        
        Thread.sleep(1100);
        assertEquals(0, cache.getRemainingTTL("A"));
        assertEquals(-1, cache.getRemainingTTL("nonexistent"));
    }
    
    @Test
    @DisplayName("Should handle remove operations")
    void testRemove() {
        cache.put("A", "1");
        
        assertEquals("1", cache.remove("A"));
        assertNull(cache.get("A"));
        assertNull(cache.remove("nonexistent"));
    }
    
    @Test
    @DisplayName("Should track statistics including evictions")
    void testStatistics() throws InterruptedException {
        cache.put("A", "1", 500);
        cache.get("A"); // Hit
        
        Thread.sleep(600);
        cache.get("A"); // Miss (expired)
        
        assertEquals(1, cache.getStats().getHits());
        assertEquals(1, cache.getStats().getMisses());
        assertTrue(cache.getStats().getEvictions() > 0);
    }
}

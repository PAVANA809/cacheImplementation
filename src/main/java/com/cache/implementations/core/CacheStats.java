package com.cache.implementations.core;

/**
 * Cache statistics holder
 */
public class CacheStats {
    private long hits = 0;
    private long misses = 0;
    private long evictions = 0;
    private long puts = 0;
    
    public void recordHit() {
        hits++;
    }
    
    public void recordMiss() {
        misses++;
    }
    
    public void recordEviction() {
        evictions++;
    }
    
    public void recordPut() {
        puts++;
    }
    
    public long getHits() {
        return hits;
    }
    
    public long getMisses() {
        return misses;
    }
    
    public long getEvictions() {
        return evictions;
    }
    
    public long getPuts() {
        return puts;
    }
    
    public double getHitRate() {
        long total = hits + misses;
        return total == 0 ? 0.0 : (double) hits / total;
    }
    
    public void reset() {
        hits = 0;
        misses = 0;
        evictions = 0;
        puts = 0;
    }
    
    @Override
    public String toString() {
        return String.format("CacheStats{hits=%d, misses=%d, evictions=%d, puts=%d, hitRate=%.2f%%}", 
                           hits, misses, evictions, puts, getHitRate() * 100);
    }
}

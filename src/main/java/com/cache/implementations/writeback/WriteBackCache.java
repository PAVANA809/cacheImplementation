package com.cache.implementations.writeback;

import com.cache.implementations.core.Cache;
import com.cache.implementations.core.CacheStats;
import com.cache.implementations.writethrough.WriteThroughCache.DataStore;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Write-Back (Write-Behind) Cache Implementation
 * Writes are cached and periodically flushed to the data store
 * 
 * @param <K> Key type
 * @param <V> Value type
 */
public class WriteBackCache<K, V> implements Cache<K, V> {
    
    private final Map<K, V> cache;
    private final Map<K, V> dirtyEntries;
    private final DataStore<K, V> dataStore;
    private final ScheduledExecutorService writeBackExecutor;
    private final CacheStats stats;
    private final long writeBackDelayMillis;
    
    public WriteBackCache(DataStore<K, V> dataStore, long writeBackDelayMillis) {
        this.cache = new ConcurrentHashMap<>();
        this.dirtyEntries = new ConcurrentHashMap<>();
        this.dataStore = dataStore;
        this.writeBackDelayMillis = writeBackDelayMillis;
        this.stats = new CacheStats();
        
        this.writeBackExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "WriteBackCache-WriteBack");
            t.setDaemon(true);
            return t;
        });
        
        // Schedule periodic write-back
        writeBackExecutor.scheduleAtFixedRate(
            this::flushDirtyEntries,
            writeBackDelayMillis,
            writeBackDelayMillis,
            TimeUnit.MILLISECONDS
        );
    }
    
    @Override
    public void put(K key, V value) {
        stats.recordPut();
        
        // Update cache immediately
        cache.put(key, value);
        
        // Mark as dirty for later write-back
        dirtyEntries.put(key, value);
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
        // Remove from cache
        V value = cache.remove(key);
        
        // Remove from dirty entries (no need to write back)
        dirtyEntries.remove(key);
        
        // Remove from data store immediately
        dataStore.delete(key);
        
        return value;
    }
    
    @Override
    public boolean containsKey(K key) {
        return cache.containsKey(key) || dataStore.contains(key);
    }
    
    @Override
    public int size() {
        return cache.size();
    }
    
    @Override
    public void clear() {
        cache.clear();
        dirtyEntries.clear();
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
     * Force flush all dirty entries to data store
     */
    public void flush() {
        flushDirtyEntries();
    }
    
    /**
     * Get the number of dirty entries waiting to be written back
     */
    public int getDirtyCount() {
        return dirtyEntries.size();
    }
    
    /**
     * Shutdown the write-back executor and flush remaining entries
     */
    public void shutdown() {
        writeBackExecutor.shutdown();
        
        // Flush any remaining dirty entries
        flushDirtyEntries();
        
        try {
            if (!writeBackExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                writeBackExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            writeBackExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
    
    private void flushDirtyEntries() {
        if (dirtyEntries.isEmpty()) {
            return;
        }
        
        // Create a snapshot of dirty entries
        Map<K, V> toFlush = new HashMap<>(dirtyEntries);
        
        // Write to data store
        for (Map.Entry<K, V> entry : toFlush.entrySet()) {
            try {
                dataStore.store(entry.getKey(), entry.getValue());
                // Remove from dirty entries only after successful write
                dirtyEntries.remove(entry.getKey());
            } catch (Exception e) {
                // Log error but continue with other entries
                System.err.println("Failed to write back entry: " + entry.getKey() + ", error: " + e.getMessage());
            }
        }
    }
}

package com.cache.implementations.lru;

import com.cache.implementations.core.Cache;
import com.cache.implementations.core.CacheStats;

import java.util.HashMap;
import java.util.Map;

/**
 * LRU (Least Recently Used) Cache Implementation
 * Uses a doubly linked list + HashMap for O(1) operations
 * 
 * @param <K> Key type
 * @param <V> Value type
 */
public class LRUCache<K, V> implements Cache<K, V> {
    
    private final int capacity;
    private final Map<K, Node<K, V>> cache;
    private final Node<K, V> head;
    private final Node<K, V> tail;
    private final CacheStats stats;
    
    /**
     * Node class for doubly linked list
     */
    private static class Node<K, V> {
        K key;
        V value;
        Node<K, V> prev;
        Node<K, V> next;
        
        Node(K key, V value) {
            this.key = key;
            this.value = value;
        }
    }
    
    public LRUCache(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("Capacity must be positive");
        }
        
        this.capacity = capacity;
        this.cache = new HashMap<>();
        this.stats = new CacheStats();
        
        // Initialize dummy head and tail nodes
        this.head = new Node<>(null, null);
        this.tail = new Node<>(null, null);
        head.next = tail;
        tail.prev = head;
    }
    
    @Override
    public void put(K key, V value) {
        stats.recordPut();
        
        Node<K, V> existing = cache.get(key);
        if (existing != null) {
            // Update existing node
            existing.value = value;
            moveToHead(existing);
        } else {
            // Add new node
            Node<K, V> newNode = new Node<>(key, value);
            
            if (cache.size() >= capacity) {
                // Remove least recently used (tail)
                Node<K, V> lastNode = removeTail();
                cache.remove(lastNode.key);
                stats.recordEviction();
            }
            
            cache.put(key, newNode);
            addToHead(newNode);
        }
    }
    
    @Override
    public V get(K key) {
        Node<K, V> node = cache.get(key);
        if (node == null) {
            stats.recordMiss();
            return null;
        }
        
        stats.recordHit();
        // Move to head (mark as recently used)
        moveToHead(node);
        return node.value;
    }
    
    @Override
    public V remove(K key) {
        Node<K, V> node = cache.get(key);
        if (node == null) {
            return null;
        }
        
        cache.remove(key);
        removeNode(node);
        return node.value;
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
        head.next = tail;
        tail.prev = head;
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
    
    // Helper methods for doubly linked list operations
    
    private void addToHead(Node<K, V> node) {
        node.prev = head;
        node.next = head.next;
        head.next.prev = node;
        head.next = node;
    }
    
    private void removeNode(Node<K, V> node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }
    
    private void moveToHead(Node<K, V> node) {
        removeNode(node);
        addToHead(node);
    }
    
    private Node<K, V> removeTail() {
        Node<K, V> lastNode = tail.prev;
        removeNode(lastNode);
        return lastNode;
    }
}

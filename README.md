# Cache Implementations Template

A comprehensive Java project template demonstrating various cache implementation strategies using Maven for dependency management.

## 📋 Overview

This project provides implementations of different caching algorithms and strategies commonly used in software development. Each implementation follows a common interface and includes comprehensive tests and performance benchmarks.

## 🚀 Cache Implementations

### 1. LRU Cache (Least Recently Used)
- **File**: `src/main/java/com/cache/implementations/lru/LRUCache.java`
- **Algorithm**: Evicts the least recently accessed item when capacity is reached
- **Data Structure**: HashMap + Doubly Linked List
- **Time Complexity**: O(1) for get, put, and remove operations
- **Use Case**: General-purpose caching where recently accessed items are more likely to be accessed again

### 2. LFU Cache (Least Frequently Used)
- **File**: `src/main/java/com/cache/implementations/lfu/LFUCache.java`
- **Algorithm**: Evicts the least frequently accessed item when capacity is reached
- **Data Structure**: HashMap + HashMap of LinkedHashSets for frequency tracking
- **Time Complexity**: O(1) for all operations
- **Use Case**: Scenarios where access frequency is a good predictor of future access

### 3. FIFO Cache (First In First Out)
- **File**: `src/main/java/com/cache/implementations/fifo/FIFOCache.java`
- **Algorithm**: Evicts the oldest inserted item when capacity is reached
- **Data Structure**: HashMap + Queue
- **Time Complexity**: O(1) for all operations
- **Use Case**: Simple scenarios where insertion order determines eviction priority

### 4. TTL Cache (Time To Live)
- **File**: `src/main/java/com/cache/implementations/ttl/TTLCache.java`
- **Algorithm**: Items expire after a specified time period
- **Features**: 
  - Configurable default TTL
  - Per-entry custom TTL
  - Automatic cleanup of expired entries
  - Thread-safe implementation
- **Use Case**: Scenarios where data freshness is important

### 5. Write-Through Cache
- **File**: `src/main/java/com/cache/implementations/writethrough/WriteThroughCache.java`
- **Algorithm**: All writes go through to the underlying data store immediately
- **Features**:
  - Consistent data between cache and store
  - Pluggable data store interface
  - Cache-aside pattern support
- **Use Case**: When data consistency is critical

### 6. Write-Back Cache (Write-Behind)
- **File**: `src/main/java/com/cache/implementations/writeback/WriteBackCache.java`
- **Algorithm**: Writes are cached and periodically flushed to the data store
- **Features**:
  - Improved write performance
  - Configurable write-back delay
  - Automatic dirty entry tracking
  - Graceful shutdown with flush
- **Use Case**: When write performance is more important than immediate consistency

## 🏗️ Project Structure

```
cache-implementations/
├── pom.xml                                 # Maven configuration
├── README.md                              # This file
└── src/
    ├── main/java/com/cache/implementations/
    │   ├── core/
    │   │   ├── Cache.java                 # Base cache interface
    │   │   └── CacheStats.java           # Statistics tracking
    │   ├── fifo/
    │   │   └── FIFOCache.java            # FIFO implementation
    │   ├── lfu/
    │   │   └── LFUCache.java             # LFU implementation
    │   ├── lru/
    │   │   └── LRUCache.java             # LRU implementation
    │   ├── ttl/
    │   │   └── TTLCache.java             # TTL implementation
    │   ├── writethrough/
    │   │   └── WriteThroughCache.java    # Write-through implementation
    │   ├── writeback/
    │   │   └── WriteBackCache.java       # Write-back implementation
    │   ├── performance/
    │   │   └── CachePerformanceTest.java # Performance benchmarks
    │   └── CacheDemo.java                # Demo application
    └── test/java/com/cache/implementations/
        ├── lru/
        │   └── LRUCacheTest.java         # LRU cache tests
        └── ttl/
            └── TTLCacheTest.java         # TTL cache tests
```

## 🛠️ Dependencies

The project includes the following dependencies for reference and comparison:

- **Testing**: JUnit 5
- **Cache Libraries**: Caffeine, Guava, EhCache, Hazelcast
- **Data Store**: Jedis (Redis client)
- **Logging**: SLF4J + Logback
- **Utilities**: Apache Commons Lang

## 🚀 Getting Started

### Prerequisites
- Java 17 or higher
- Maven 3.6 or higher

### Building the Project
```bash
mvn clean compile
```

### Running Tests
```bash
mvn test
```

### Running the Demo (Simple)
```bash
# Make the script executable and run
chmod +x run-demo.sh
./run-demo.sh
```

### Running the Demo (Manual)
```bash
mvn compile
java -cp target/classes com.cache.implementations.CacheDemo
```

### Running Performance Tests
```bash
mvn exec:java -Dexec.mainClass="com.cache.implementations.performance.CachePerformanceTest"
```

### Generating Test Coverage Report
```bash
mvn jacoco:report
```

## 📚 Usage Examples

### Basic Usage
```java
// Create an LRU cache with capacity of 100
Cache<String, String> cache = new LRUCache<>(100);

// Store values
cache.put("key1", "value1");
cache.put("key2", "value2");

// Retrieve values
String value = cache.get("key1");

// Check statistics
CacheStats stats = cache.getStats();
System.out.println("Hit rate: " + stats.getHitRate());
```

### TTL Cache with Custom Expiration
```java
TTLCache<String, String> ttlCache = new TTLCache<>(5000); // 5 second default TTL

// Put with default TTL
ttlCache.put("key1", "value1");

// Put with custom TTL (10 seconds)
ttlCache.put("key2", "value2", 10000);

// Check remaining TTL
long remaining = ttlCache.getRemainingTTL("key1");
```

### Write-Through Cache with Custom Data Store
```java
DataStore<String, String> dataStore = new WriteThroughCache.InMemoryDataStore<>();
Cache<String, String> cache = new WriteThroughCache<>(dataStore);

cache.put("key", "value"); // Writes to both cache and data store
String value = cache.get("key"); // Reads from cache, falls back to data store
```

## 🧪 Testing Strategy

The project includes comprehensive tests covering:

- **Functional Tests**: Verify correct behavior of each cache implementation
- **Edge Cases**: Boundary conditions, error scenarios
- **Concurrency Tests**: Thread safety verification
- **Performance Tests**: Benchmark different implementations
- **Statistics Tests**: Verify metrics collection

## 📊 Performance Characteristics

| Cache Type | Get | Put | Remove | Space | Notes |
|------------|-----|-----|--------|-------|-------|
| LRU | O(1) | O(1) | O(1) | O(n) | Best general-purpose cache |
| LFU | O(1) | O(1) | O(1) | O(n) | Good for frequency-based patterns |
| FIFO | O(1) | O(1) | O(1) | O(n) | Simple, predictable behavior |
| TTL | O(1) | O(1) | O(1) | O(n) | Automatic expiration |
| Write-Through | O(1) | O(k) | O(k) | O(n) | k = data store latency |
| Write-Back | O(1) | O(1) | O(1) | O(n) | Delayed write consistency |

## 🎯 Learning Objectives

This template is designed to help you:

1. **Understand Different Caching Strategies**: Learn when and why to use each type
2. **Practice Data Structure Design**: See how different data structures affect performance
3. **Implement Thread-Safe Code**: Understand concurrency challenges in caching
4. **Performance Analysis**: Learn to benchmark and optimize cache performance
5. **Test-Driven Development**: Practice writing comprehensive tests
6. **Design Patterns**: Explore common patterns in cache implementations

## 🔧 Exercises and Extensions

### Beginner Exercises
1. Implement a simple Random Replacement cache
2. Add size-based eviction to TTL cache
3. Create a cache wrapper that adds compression

### Intermediate Exercises
1. Implement an Adaptive Replacement Cache (ARC)
2. Add persistence to Write-Back cache
3. Create a distributed cache using multiple nodes
4. Implement cache warming strategies

### Advanced Exercises
1. Build a multi-level cache hierarchy
2. Implement a cache with different eviction policies per partition
3. Create a cache that adapts its strategy based on access patterns
4. Build a cache with machine learning-based prediction

## 📝 Contributing

Feel free to extend this template with additional cache implementations or improvements:

1. Fork the project
2. Create a feature branch
3. Add your implementation with tests
4. Update documentation
5. Submit a pull request

## 📖 References

- [Cache Replacement Policies](https://en.wikipedia.org/wiki/Cache_replacement_policies)
- [Caffeine Cache Documentation](https://github.com/ben-manes/caffeine)
- [Google Guava Cache](https://github.com/google/guava/wiki/CachesExplained)
- [Effective Java by Joshua Bloch](https://www.oracle.com/java/technologies/effective-java.html)

## 📄 License

This project template is provided for educational purposes. Feel free to use and modify as needed for your learning and projects.

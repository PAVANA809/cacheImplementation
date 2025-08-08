# Cache Implementations - Quick Start Guide

## 📁 Project Structure
```
cache-implementations/
├── src/main/java/com/cache/implementations/
│   ├── core/               # Base interfaces and utilities
│   ├── lru/               # LRU Cache implementation
│   ├── lfu/               # LFU Cache implementation
│   ├── fifo/              # FIFO Cache implementation
│   ├── ttl/               # TTL Cache implementation
│   ├── writethrough/      # Write-Through Cache implementation
│   ├── writeback/         # Write-Back Cache implementation
│   ├── performance/       # Performance benchmarks
│   └── CacheDemo.java     # Main demo class
├── src/test/java/         # Unit tests
├── pom.xml               # Maven configuration
├── run-demo.sh          # Demo runner script
└── README.md            # Detailed documentation
```

## 🚀 Quick Start

### 1. Compile the Project
```bash
mvn clean compile
```

### 2. Run the Demo
```bash
./run-demo.sh
```
or
```bash
java -cp target/classes com.cache.implementations.CacheDemo
```

### 3. Run Tests
```bash
mvn test
```

## 📊 Cache Types Summary

| Cache Type | Eviction Policy | Best For | Time Complexity |
|------------|----------------|----------|-----------------|
| **LRU** | Least Recently Used | General purpose, temporal locality | O(1) |
| **LFU** | Least Frequently Used | Frequency-based access patterns | O(1) |
| **FIFO** | First In First Out | Simple, predictable eviction | O(1) |
| **TTL** | Time-based expiration | Data freshness requirements | O(1) |
| **Write-Through** | Cache + immediate store | Data consistency critical | O(1) + store latency |
| **Write-Back** | Cache + delayed store | High write performance | O(1) |

## 🔧 Usage Examples

### Basic Cache Usage
```java
Cache<String, String> cache = new LRUCache<>(100);
cache.put("key", "value");
String value = cache.get("key");
```

### TTL Cache
```java
TTLCache<String, String> ttlCache = new TTLCache<>(5000); // 5 seconds
ttlCache.put("key", "value", 10000); // Custom 10 seconds TTL
```

### Performance Monitoring
```java
CacheStats stats = cache.getStats();
System.out.println("Hit rate: " + stats.getHitRate());
```

## 📝 Exercise Ideas

### Beginner
- [ ] Implement a Random Replacement cache
- [ ] Add cache capacity monitoring
- [ ] Create thread-safe wrappers

### Intermediate
- [ ] Implement ARC (Adaptive Replacement Cache)
- [ ] Add cache persistence
- [ ] Create cache hierarchies

### Advanced
- [ ] Build distributed cache system
- [ ] Implement ML-based prediction
- [ ] Add cache partitioning strategies

## 🧪 Testing

- **Unit Tests**: Located in `src/test/java/`
- **Performance Tests**: `CachePerformanceTest.java`
- **Concurrency Tests**: `CacheConcurrencyTest.java`

Run all tests:
```bash
mvn test
```

## 📈 Performance Benchmarking

```bash
java -cp target/classes com.cache.implementations.performance.CachePerformanceTest
```

## 🔗 VS Code Integration

The project includes VS Code tasks:
- **Compile**: Ctrl+Shift+P → "Tasks: Run Task" → "Compile Cache Implementations"
- **Test**: Ctrl+Shift+P → "Tasks: Run Task" → "Test Cache Implementations"
- **Demo**: Ctrl+Shift+P → "Tasks: Run Task" → "Run Cache Demo"

## 📚 Learning Path

1. **Start with LRU**: Most commonly used, good balance of performance and memory
2. **Understand TTL**: Important for web applications and data freshness
3. **Study Write policies**: Critical for data persistence scenarios
4. **Explore LFU/FIFO**: Specialized use cases
5. **Performance tuning**: Benchmarking and optimization

## 🎯 Key Concepts

- **Cache Hit/Miss**: Understanding cache effectiveness
- **Eviction Policies**: When and how to remove entries
- **Thread Safety**: Concurrent access considerations
- **Memory Management**: Preventing memory leaks
- **Performance Trade-offs**: Space vs. time complexity

## 📞 Troubleshooting

### Compilation Issues
- Ensure Java 17+ is installed
- Check Maven is properly configured
- Verify all dependencies are available

### Runtime Issues
- Check for sufficient heap memory
- Verify proper cache sizing
- Monitor for memory leaks in long-running tests

### Test Failures
- Check for timing-sensitive tests (TTL cache)
- Verify thread safety in concurrent tests
- Ensure proper cleanup in tearDown methods

## 🔄 Next Steps

1. Implement additional cache types (2Q, CLOCK, etc.)
2. Add metrics and monitoring
3. Create cache configuration framework
4. Integrate with Spring Boot
5. Add Redis/database backends
6. Implement cache warming strategies

---

**Happy Caching! 🚀**

# 🚀 Virtual Threads (Project Loom) - Implementation Guide

## 📋 Overview

This document provides a complete guide for implementing Virtual Threads (Project Loom) across all microservices in the Social Media Backend platform.

**Status**: ⚠️ NOT IMPLEMENTED  
**Java Version**: ✅ Java 25 (Virtual Threads Stable since Java 21)  
**Spring Boot**: ✅ 3.5.6 (Full Virtual Thread Support)  
**Priority**: HIGH - Immediate performance gains with minimal code changes

---

## 🎯 Why Virtual Threads?

### Current Limitations (Platform Threads)
- ❌ Limited to ~200-500 concurrent threads per service
- ❌ Each thread consumes ~1 MB of memory
- ❌ Thread pool exhaustion under high load
- ❌ Complex reactive programming required for scalability

### Benefits of Virtual Threads
- ✅ **Massive Concurrency**: Millions of virtual threads vs. thousands of platform threads
- ✅ **Memory Efficient**: ~1 KB per virtual thread vs. 1 MB per platform thread
- ✅ **Improved Throughput**: 5-10x for I/O-bound operations
- ✅ **Simplified Code**: No need for complex reactive programming
- ✅ **Better Debugging**: Natural stack traces
- ✅ **Zero Code Changes**: Just configuration!

---

## 📊 Expected Performance Improvements

### Throughput Improvements

| Service | Current (Platform Threads) | With Virtual Threads | Improvement |
|---------|---------------------------|---------------------|-------------|
| **API Gateway** | 500 req/s | 2,500+ req/s | 5x |
| **Auth Service** | 400 req/s | 2,000+ req/s | 5x |
| **User Service** | 600 req/s | 3,000+ req/s | 5x |
| **Media Service** | 300 req/s | 1,500+ req/s | 5x |
| **Feed Service** | 400 req/s | 2,000+ req/s | 5x |

### Concurrency Improvements

| Metric | Platform Threads | Virtual Threads | Improvement |
|--------|-----------------|-----------------|-------------|
| **Max Threads** | 200-500 | 10,000+ | 20-50x |
| **Memory per Thread** | 1 MB | ~1 KB | 1000x |
| **Thread Creation** | Expensive (~1ms) | Cheap (~1μs) | 1000x |
| **Context Switch** | OS-level | JVM-level | 10-100x faster |

### Resource Savings

| Service | Platform Thread Memory | Virtual Thread Memory | Savings |
|---------|----------------------|---------------------|---------|
| 200 threads | 200 MB | 200 KB | 99.9% |
| 10,000 threads | 10 GB | 10 MB | 99.9% |

---

## 🛠️ Implementation Plan

### Phase 1: Enable Virtual Threads (Week 1) ⭐ PRIORITY

#### Step 1: Update All Application Properties

**File**: `application.yml` (or `application.properties`)

**Add to ALL services**:
- api-gateway
- auth-service
- user-service
- media-service
- feed-service
- content-generator-testing
- content-viewer-testing
- messaging-service (if exists)

```yaml
spring:
  threads:
    virtual:
      enabled: true  # Enable virtual threads globally

server:
  tomcat:
    threads:
      max: 1000  # Can handle many more with virtual threads
      min-spare: 50

# Enable metrics to monitor thread usage
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,threaddump
  metrics:
    enable:
      jvm: true
      process: true
      system: true
```

---

#### Step 2: Update Docker Compose (Optional JVM Tuning)

**File**: `docker-compose.yml`

Add JVM flags for optimal virtual thread performance:

```yaml
services:
  api-gateway:
    # ...existing config...
    environment:
      - JAVA_OPTS=-XX:+UseZGC -XX:+UnlockExperimentalVMOptions -Xmx2g -Xms512m
      - SPRING_THREADS_VIRTUAL_ENABLED=true

  auth-service:
    # ...existing config...
    environment:
      - JAVA_OPTS=-XX:+UseZGC -Xmx1g -Xms256m
      - SPRING_THREADS_VIRTUAL_ENABLED=true

  # Repeat for all services...
```

---

#### Step 3: Programmatic Configuration (Alternative)

**File**: `Application.java` (each service)

```java
package com.pm.gateway;

import org.apache.coyote.ProtocolHandler;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.web.embedded.tomcat.TomcatProtocolHandlerCustomizer;
import org.springframework.context.annotation.Bean;

import java.util.concurrent.Executors;

@SpringBootApplication
public class ApiGatewayApplication {
    
    public static void main(String[] args) {
        // Enable virtual threads via system property
        System.setProperty("spring.threads.virtual.enabled", "true");
        SpringApplication.run(ApiGatewayApplication.class, args);
    }
    
    /**
     * Configure Tomcat to use virtual threads for request handling
     */
    @Bean
    public TomcatProtocolHandlerCustomizer<?> protocolHandlerVirtualThreadExecutorCustomizer() {
        return protocolHandler -> {
            protocolHandler.setExecutor(Executors.newVirtualThreadPerTaskExecutor());
        };
    }
}
```

---

### Phase 2: Optimize Database Access (Week 2)

#### Configure HikariCP for Virtual Threads

**File**: `application.yml` (services with databases)

```yaml
spring:
  datasource:
    hikari:
      maximum-pool-size: 100  # Can be higher with virtual threads
      minimum-idle: 20
      connection-timeout: 30000
      idle-timeout: 600000
      max-lifetime: 1800000
      leak-detection-threshold: 60000
```

#### Parallel Database Queries

**Example**: `UserService.java`

```java
package com.pm.user.service;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import lombok.RequiredArgsConstructor;

import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class UserService {
    
    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final FollowRepository followRepository;
    
    /**
     * Get user profile with parallel database queries
     * Now uses virtual threads automatically!
     */
    public UserProfileDTO getUserProfile(Long userId) {
        // All these queries run in parallel on virtual threads
        var userFuture = CompletableFuture.supplyAsync(() -> 
            userRepository.findById(userId).orElseThrow()
        );
        
        var postsCountFuture = CompletableFuture.supplyAsync(() -> 
            postRepository.countByUserId(userId)
        );
        
        var followersCountFuture = CompletableFuture.supplyAsync(() -> 
            followRepository.countFollowersByUserId(userId)
        );
        
        var followingCountFuture = CompletableFuture.supplyAsync(() -> 
            followRepository.countFollowingByUserId(userId)
        );
        
        // Wait for all queries to complete
        CompletableFuture.allOf(
            userFuture, postsCountFuture, 
            followersCountFuture, followingCountFuture
        ).join();
        
        return UserProfileDTO.builder()
            .user(userFuture.join())
            .postsCount(postsCountFuture.join())
            .followersCount(followersCountFuture.join())
            .followingCount(followingCountFuture.join())
            .build();
    }
    
    /**
     * Async method for non-blocking operations
     */
    @Async
    public CompletableFuture<User> findUserAsync(Long id) {
        return CompletableFuture.completedFuture(
            userRepository.findById(id).orElse(null)
        );
    }
}
```

---

### Phase 3: Optimize External API Calls (Week 3)

#### Feed Service with ML Model Integration

**Example**: `FeedService.java`

```java
package com.pm.feed.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.concurrent.CompletableFuture;

@Service
@RequiredArgsConstructor
public class FeedService {
    
    private final PostRepository postRepository;
    private final RestTemplate mlServiceClient;
    
    /**
     * Generate personalized feed with parallel processing
     */
    public FeedResponse getPersonalizedFeed(Long userId, int limit) {
        // Step 1: Fetch candidate posts (virtual thread)
        var candidatePostsFuture = CompletableFuture.supplyAsync(() ->
            postRepository.findRecentPosts(limit * 10)
        );
        
        // Step 2: Fetch user preferences (virtual thread)
        var userPrefsFuture = CompletableFuture.supplyAsync(() ->
            fetchUserPreferences(userId)
        );
        
        // Wait for both
        CompletableFuture.allOf(candidatePostsFuture, userPrefsFuture).join();
        
        var candidatePosts = candidatePostsFuture.join();
        var userPrefs = userPrefsFuture.join();
        
        // Step 3: Call ML service for ranking (virtual thread - non-blocking)
        var rankedPosts = CompletableFuture.supplyAsync(() ->
            mlServiceClient.postForObject(
                "http://ml-model:5000/rank",
                new RankRequest(userId, candidatePosts, userPrefs),
                RankedPostsResponse.class
            )
        ).join();
        
        return new FeedResponse(rankedPosts.getPosts().subList(0, limit));
    }
    
    /**
     * Generate multiple feeds in parallel
     */
    public DashboardData getDashboard(Long userId) {
        var forYouFuture = CompletableFuture.supplyAsync(() -> 
            getForYouFeed(userId)
        );
        
        var followingFuture = CompletableFuture.supplyAsync(() -> 
            getFollowingFeed(userId)
        );
        
        var trendingFuture = CompletableFuture.supplyAsync(() -> 
            getTrendingFeed()
        );
        
        // All feeds generated in parallel!
        CompletableFuture.allOf(forYouFuture, followingFuture, trendingFuture).join();
        
        return DashboardData.builder()
            .forYouFeed(forYouFuture.join())
            .followingFeed(followingFuture.join())
            .trendingFeed(trendingFuture.join())
            .build();
    }
}
```

---

#### Media Service with Parallel S3 Operations

**Example**: `MediaService.java`

```java
package com.pm.media.service;

import org.springframework.stereotype.Service;
import software.amazon.awssdk.services.s3.S3Client;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MediaService {
    
    private final S3Client s3Client;
    private final FfmpegService ffmpegService;
    
    /**
     * Process video with parallel operations
     */
    public VideoProcessingResult processVideo(MultipartFile videoFile, Long userId) {
        var videoId = generateVideoId();
        
        // Step 1: Upload original video (virtual thread)
        var uploadFuture = CompletableFuture.supplyAsync(() ->
            uploadToS3(videoFile, videoId, "original")
        );
        
        // Step 2: Generate thumbnail (virtual thread)
        var thumbnailFuture = CompletableFuture.supplyAsync(() -> {
            var thumbnail = ffmpegService.generateThumbnail(videoFile);
            return uploadToS3(thumbnail, videoId, "thumbnail");
        });
        
        // Step 3: Extract metadata (virtual thread)
        var metadataFuture = CompletableFuture.supplyAsync(() ->
            ffmpegService.extractMetadata(videoFile)
        );
        
        // Wait for all operations
        CompletableFuture.allOf(uploadFuture, thumbnailFuture, metadataFuture).join();
        
        // Step 4: Start transcoding asynchronously (non-blocking)
        CompletableFuture.runAsync(() -> 
            transcodeToMultipleResolutions(videoFile, videoId)
        );
        
        return VideoProcessingResult.builder()
            .videoId(videoId)
            .originalUrl(uploadFuture.join())
            .thumbnailUrl(thumbnailFuture.join())
            .metadata(metadataFuture.join())
            .status("PROCESSING")
            .build();
    }
    
    /**
     * Transcode to multiple resolutions in parallel
     */
    private void transcodeToMultipleResolutions(MultipartFile video, String videoId) {
        List<String> resolutions = List.of("360p", "480p", "720p", "1080p");
        
        // All resolutions transcoded in parallel!
        var futures = resolutions.stream()
            .map(resolution -> CompletableFuture.runAsync(() -> {
                var transcoded = ffmpegService.transcode(video, resolution);
                uploadToS3(transcoded, videoId, resolution);
            }))
            .collect(Collectors.toList());
        
        // Wait for all transcoding to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
    }
}
```

---

### Phase 4: Monitoring & Benchmarking (Week 4)

#### Configure Actuator Metrics

**File**: `application.yml`

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,prometheus,threaddump
  endpoint:
    health:
      show-details: always
    metrics:
      enabled: true
  metrics:
    enable:
      jvm: true
      process: true
      system: true
      tomcat: true
    export:
      prometheus:
        enabled: true
    tags:
      application: ${spring.application.name}
      environment: ${spring.profiles.active:default}
```

#### Custom Thread Metrics

**File**: `ThreadMetricsConfig.java`

```java
package com.pm.gateway.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.binder.jvm.ExecutorServiceMetrics;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.concurrent.Executors;

@Configuration
public class ThreadMetricsConfig {
    
    @Bean
    public ExecutorServiceMetrics virtualThreadMetrics(MeterRegistry registry) {
        var executor = Executors.newVirtualThreadPerTaskExecutor();
        return new ExecutorServiceMetrics(executor, "virtual-threads", registry);
    }
}
```

#### Grafana Dashboard Queries

**Prometheus Queries**:

```promql
# Thread count
jvm_threads_live_threads{application="api-gateway"}

# Virtual thread count (requires custom metrics)
virtual_threads_active{application="api-gateway"}

# Request throughput
rate(http_server_requests_seconds_count{application="api-gateway"}[1m])

# Response time (p99)
histogram_quantile(0.99, rate(http_server_requests_seconds_bucket{application="api-gateway"}[5m]))

# Memory usage
jvm_memory_used_bytes{application="api-gateway",area="heap"}
```

---

## 🧪 Testing & Benchmarking

### Load Testing Script

**File**: `scripts/load-test-virtual-threads.sh`

```bash
#!/bin/bash

echo "=== Virtual Threads Load Test ==="

# Test configurations
SERVICES=("api-gateway" "auth-service" "user-service" "feed-service")
CONCURRENT_USERS=(100 500 1000 5000 10000)
TEST_DURATION="60s"

for service in "${SERVICES[@]}"; do
    echo "Testing $service..."
    
    for users in "${CONCURRENT_USERS[@]}"; do
        echo "  -> $users concurrent users"
        
        # Using Apache Bench
        ab -n $((users * 100)) -c $users -t 60 \
           http://localhost:8080/$service/actuator/health \
           > results/${service}_${users}_users.txt
        
        # Or using wrk
        wrk -t12 -c$users -d${TEST_DURATION} \
            http://localhost:8080/$service/actuator/health \
            > results/${service}_${users}_users_wrk.txt
    done
done

echo "Load testing complete! Results in ./results/"
```

### Performance Comparison Script

**File**: `scripts/compare-performance.py`

```python
#!/usr/bin/env python3
import requests
import time
import statistics

def benchmark_endpoint(url, num_requests=1000, concurrent=100):
    """Benchmark an endpoint"""
    start_time = time.time()
    
    # Simulate concurrent requests
    times = []
    for i in range(num_requests):
        req_start = time.time()
        response = requests.get(url)
        req_time = time.time() - req_start
        times.append(req_time)
    
    total_time = time.time() - start_time
    
    return {
        'total_time': total_time,
        'throughput': num_requests / total_time,
        'avg_response': statistics.mean(times),
        'p50': statistics.median(times),
        'p95': statistics.quantiles(times, n=20)[18],
        'p99': statistics.quantiles(times, n=100)[98]
    }

if __name__ == "__main__":
    services = [
        "http://localhost:8080/actuator/health",
        "http://localhost:8081/api/users/1",
        "http://localhost:8083/api/feed/1"
    ]
    
    print("=== Performance Benchmark ===\n")
    
    for service in services:
        print(f"Testing: {service}")
        results = benchmark_endpoint(service)
        print(f"  Throughput: {results['throughput']:.2f} req/s")
        print(f"  Avg Response: {results['avg_response']*1000:.2f} ms")
        print(f"  P95: {results['p95']*1000:.2f} ms")
        print(f"  P99: {results['p99']*1000:.2f} ms")
        print()
```

---

## ✅ Implementation Checklist

### Week 1: Configuration
- [ ] Enable virtual threads in api-gateway/application.yml
- [ ] Enable virtual threads in auth-service/application.yml
- [ ] Enable virtual threads in user-service/application.yml
- [ ] Enable virtual threads in media-service/application.yml
- [ ] Enable virtual threads in feed-service/application.yml
- [ ] Enable virtual threads in content-generator-testing/application.yml
- [ ] Enable virtual threads in content-viewer-testing/application.yml
- [ ] Update docker-compose.yml with JVM flags
- [ ] Test all services locally with virtual threads
- [ ] Monitor thread count with JConsole/VisualVM

### Week 2: Database Optimization
- [ ] Update HikariCP configuration in all services
- [ ] Implement parallel queries in UserService
- [ ] Implement parallel queries in FeedService
- [ ] Implement parallel queries in MediaService
- [ ] Test concurrent database access
- [ ] Monitor connection pool usage
- [ ] Benchmark query performance

### Week 3: External API Optimization
- [ ] Refactor FeedService for parallel ML calls
- [ ] Refactor MediaService for parallel S3 operations
- [ ] Implement parallel feed generation
- [ ] Test concurrent external API requests
- [ ] Monitor API latency
- [ ] Benchmark throughput improvements

### Week 4: Monitoring & Documentation
- [ ] Configure Actuator metrics
- [ ] Create Grafana dashboards
- [ ] Set up load testing scripts
- [ ] Perform before/after benchmarks
- [ ] Document performance improvements
- [ ] Update architecture documentation
- [ ] Create troubleshooting guide

---

## 🚨 Common Issues & Solutions

### Issue 1: ThreadLocal Problems

**Problem**: Some libraries use ThreadLocal variables  
**Solution**: Use ScopedValue (Java 21+) or StructuredConcurrency

```java
// Bad: ThreadLocal (may not work correctly)
ThreadLocal<User> currentUser = new ThreadLocal<>();

// Good: ScopedValue (virtual thread friendly)
ScopedValue<User> currentUser = ScopedValue.newInstance();

// Usage
ScopedValue.where(currentUser, user).run(() -> {
    // Code that needs access to current user
});
```

### Issue 2: Synchronized Blocks

**Problem**: Long synchronized blocks can pin virtual threads  
**Solution**: Use ReentrantLock or reduce critical section

```java
// Bad: Long synchronized block
synchronized (lock) {
    // Long-running I/O operation
    database.query();
}

// Good: ReentrantLock
private final ReentrantLock lock = new ReentrantLock();

lock.lock();
try {
    database.query();
} finally {
    lock.unlock();
}
```

### Issue 3: Thread Pool Confusion

**Problem**: Mixing platform thread pools with virtual threads  
**Solution**: Remove explicit thread pools, use virtual threads directly

```java
// Bad: Creating platform thread pool
ExecutorService executor = Executors.newFixedThreadPool(100);

// Good: Use virtual threads
ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();

// Even better: Just use CompletableFuture with default executor
CompletableFuture.supplyAsync(() -> doWork());
```

---

## 📈 Success Metrics

### Before Virtual Threads
- Thread count: 200-500 per service
- Memory: 200-500 MB for threads
- Throughput: 500 req/s (API Gateway)
- Concurrent requests: 200-500
- Response time (p99): 500ms

### After Virtual Threads (Expected)
- Thread count: 10,000+ per service
- Memory: 10-50 MB for threads
- Throughput: 2,500+ req/s (API Gateway)
- Concurrent requests: 10,000+
- Response time (p99): 200ms

### Cost Savings
- Infrastructure: 30-50% reduction (fewer servers needed)
- Memory: 95% reduction for thread overhead
- Developer time: Simplified code, easier debugging

---

## 🔗 Phase 5: Structured Concurrency (Advanced) ⭐ NEW

### Overview

**Structured Concurrency** (JEP 453) is a complementary feature to Virtual Threads that provides a better way to manage concurrent tasks with clear lifecycle and error handling.

**Status**: Preview in Java 21+, Final in Java 23+  
**Priority**: MEDIUM - Implement after Virtual Threads are stable  
**Timeline**: Q2 2026 (after Phase 1-4 complete)

### Why Structured Concurrency?

**Current Problems with Unstructured Concurrency**:
```java
// Problem: Tasks may outlive their parent scope
ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor();
Future<String> user = executor.submit(() -> fetchUser(id));
Future<Integer> posts = executor.submit(() -> fetchPosts(id));
Future<List<String>> followers = executor.submit(() -> fetchFollowers(id));

// What if parent thread crashes before children complete?
// Children become orphaned threads!
// Error handling is complex and error-prone
```

**Benefits of Structured Concurrency**:
- ✅ **Automatic Cleanup**: Child tasks cannot outlive parent scope
- ✅ **Clear Error Handling**: Failures propagate to parent properly
- ✅ **Better Resource Management**: No thread leaks
- ✅ **Improved Observability**: Clear task hierarchy
- ✅ **Simplified Code**: Less boilerplate for concurrent operations

---

### Enabling Structured Concurrency

**Java 21-22 (Preview)**:
Add JVM flag: `--enable-preview`

**Java 23+ (Final)**:
No flags needed, feature is finalized

**Maven Configuration**:
```xml
<properties>
    <java.version>25</java.version>
    <maven.compiler.source>25</maven.compiler.source>
    <maven.compiler.target>25</maven.compiler.target>
</properties>
```

---

### Implementation Examples

#### Example 1: Parallel User Profile Fetching

**Before (CompletableFuture)**:
```java
@Service
public class UserService {
    
    public UserProfileDTO getUserProfile(Long userId) {
        // Unstructured - tasks may outlive method scope
        var userFuture = CompletableFuture.supplyAsync(() -> 
            userRepository.findById(userId).orElseThrow()
        );
        var postsFuture = CompletableFuture.supplyAsync(() -> 
            postRepository.countByUserId(userId)
        );
        var followersFuture = CompletableFuture.supplyAsync(() -> 
            followRepository.countFollowersByUserId(userId)
        );
        
        // Complex error handling
        try {
            CompletableFuture.allOf(userFuture, postsFuture, followersFuture).join();
            return UserProfileDTO.builder()
                .user(userFuture.join())
                .postsCount(postsFuture.join())
                .followersCount(followersFuture.join())
                .build();
        } catch (Exception e) {
            // Cleanup is manual and error-prone
            userFuture.cancel(true);
            postsFuture.cancel(true);
            followersFuture.cancel(true);
            throw new RuntimeException("Failed to fetch profile", e);
        }
    }
}
```

**After (Structured Concurrency)**:
```java
import java.util.concurrent.StructuredTaskScope;
import java.util.concurrent.StructuredTaskScope.Subtask;

@Service
public class UserService {
    
    public UserProfileDTO getUserProfile(Long userId) throws Exception {
        // Structured - all tasks complete before method returns
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            
            // Fork parallel tasks
            Subtask<User> userTask = scope.fork(() -> 
                userRepository.findById(userId).orElseThrow()
            );
            
            Subtask<Long> postsTask = scope.fork(() -> 
                postRepository.countByUserId(userId)
            );
            
            Subtask<Long> followersTask = scope.fork(() -> 
                followRepository.countFollowersByUserId(userId)
            );
            
            // Wait for all tasks (or fail fast on first error)
            scope.join();           // Wait for completion
            scope.throwIfFailed();  // Propagate any failures
            
            // All tasks succeeded, get results
            return UserProfileDTO.builder()
                .user(userTask.get())
                .postsCount(postsTask.get())
                .followersCount(followersTask.get())
                .build();
                
        } // Automatic cleanup - all tasks cancelled if scope exits
    }
}
```

**Key Improvements**:
- ✅ Tasks cannot outlive the try-with-resources scope
- ✅ Automatic cleanup on exception
- ✅ Fail-fast behavior with `ShutdownOnFailure`
- ✅ Clear error propagation
- ✅ Better resource management

---

#### Example 2: Feed Service with Timeout

**Problem**: Need to generate feed but some data sources are slow

```java
import java.time.Duration;
import java.util.concurrent.StructuredTaskScope;

@Service
public class FeedService {
    
    /**
     * Generate personalized feed with timeout protection
     */
    public FeedResponse getPersonalizedFeed(Long userId, int limit) throws Exception {
        
        // ShutdownOnSuccess: First successful result wins
        try (var scope = new StructuredTaskScope.ShutdownOnSuccess<List<Post>>()) {
            
            // Try multiple strategies in parallel
            scope.fork(() -> getMLRankedFeed(userId, limit));
            scope.fork(() -> getCollaborativeFilteringFeed(userId, limit));
            scope.fork(() -> getFallbackFeed(userId, limit));
            
            // Wait up to 2 seconds for first success
            scope.joinUntil(Instant.now().plus(Duration.ofSeconds(2)));
            
            // Get the first successful result
            List<Post> posts = scope.result();
            
            return new FeedResponse(posts);
            
        } catch (TimeoutException e) {
            // All strategies timed out, return cached feed
            return getCachedFeed(userId);
        }
    }
}
```

---

#### Example 3: Media Service with Error Recovery

```java
@Service
public class MediaService {
    
    /**
     * Process video with parallel operations and recovery
     */
    public VideoProcessingResult processVideo(MultipartFile video, Long userId) {
        
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            
            var videoId = generateVideoId();
            
            // Parallel operations
            var uploadTask = scope.fork(() -> 
                uploadToS3(video, videoId, "original")
            );
            
            var thumbnailTask = scope.fork(() -> {
                var thumb = ffmpegService.generateThumbnail(video);
                return uploadToS3(thumb, videoId, "thumbnail");
            });
            
            var metadataTask = scope.fork(() -> 
                ffmpegService.extractMetadata(video)
            );
            
            // Wait for all critical operations
            scope.join();
            scope.throwIfFailed();
            
            // All succeeded
            return VideoProcessingResult.builder()
                .videoId(videoId)
                .originalUrl(uploadTask.get())
                .thumbnailUrl(thumbnailTask.get())
                .metadata(metadataTask.get())
                .status("COMPLETED")
                .build();
                
        } catch (Exception e) {
            log.error("Video processing failed", e);
            
            // Structured cleanup already happened automatically
            return VideoProcessingResult.builder()
                .status("FAILED")
                .error(e.getMessage())
                .build();
        }
    }
}
```

---

#### Example 4: Custom Task Scope for Advanced Control

```java
/**
 * Custom scope that collects all results, even if some fail
 */
public class AllResultsScope<T> extends StructuredTaskScope<T> {
    
    private final List<T> results = new CopyOnWriteArrayList<>();
    private final List<Throwable> errors = new CopyOnWriteArrayList<>();
    
    @Override
    protected void handleComplete(Subtask<? extends T> subtask) {
        switch (subtask.state()) {
            case SUCCESS -> results.add(subtask.get());
            case FAILED -> errors.add(subtask.exception());
        }
    }
    
    public List<T> results() {
        return Collections.unmodifiableList(results);
    }
    
    public List<Throwable> errors() {
        return Collections.unmodifiableList(errors);
    }
    
    public boolean hasErrors() {
        return !errors.isEmpty();
    }
}

// Usage example
@Service
public class FeedService {
    
    /**
     * Fetch from multiple sources, collect all available results
     */
    public DashboardData getDashboard(Long userId) throws Exception {
        
        try (var scope = new AllResultsScope<FeedSection>()) {
            
            scope.fork(() -> new FeedSection("forYou", getForYouFeed(userId)));
            scope.fork(() -> new FeedSection("following", getFollowingFeed(userId)));
            scope.fork(() -> new FeedSection("trending", getTrendingFeed()));
            scope.fork(() -> new FeedSection("nearby", getNearbyFeed(userId)));
            
            scope.join();
            
            // Get all successful results (partial success is OK)
            var sections = scope.results();
            
            if (scope.hasErrors()) {
                log.warn("Some feeds failed: {}", scope.errors());
            }
            
            return new DashboardData(sections);
        }
    }
}
```

---

### Comparison: Structured vs. Unstructured

| Aspect | Unstructured (CompletableFuture) | Structured (StructuredTaskScope) |
|--------|----------------------------------|----------------------------------|
| **Lifecycle** | Tasks may outlive parent | Tasks bound to scope |
| **Error Handling** | Manual, complex | Automatic propagation |
| **Cleanup** | Manual cancellation | Automatic on scope exit |
| **Thread Leaks** | Possible | Impossible |
| **Code Clarity** | More boilerplate | Cleaner, clearer intent |
| **Debugging** | Harder to trace | Clear task hierarchy |
| **Resource Safety** | Developer responsibility | Guaranteed by scope |

---

### Best Practices

#### 1. Always Use Try-With-Resources

```java
// Good: Guaranteed cleanup
try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
    // ... fork tasks
    scope.join();
}

// Bad: Manual cleanup required
var scope = new StructuredTaskScope.ShutdownOnFailure();
// ... fork tasks
scope.join();
scope.close(); // Easy to forget!
```

---

#### 2. Choose the Right Scope Type

```java
// ShutdownOnFailure: All must succeed
try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
    // Use for critical operations where any failure is unacceptable
}

// ShutdownOnSuccess: First success wins
try (var scope = new StructuredTaskScope.ShutdownOnSuccess<Result>()) {
    // Use for redundant strategies or fallback mechanisms
}

// Custom: Collect all results
try (var scope = new AllResultsScope<Result>()) {
    // Use when partial success is acceptable
}
```

---

#### 3. Add Timeouts

```java
try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
    var task1 = scope.fork(() -> slowOperation1());
    var task2 = scope.fork(() -> slowOperation2());
    
    // Timeout after 5 seconds
    scope.joinUntil(Instant.now().plusSeconds(5));
    scope.throwIfFailed();
    
    return new Result(task1.get(), task2.get());
}
```

---

#### 4. Combine with ScopedValue (Thread-Local Replacement)

```java
// ScopedValue: Virtual thread friendly context
private static final ScopedValue<User> CURRENT_USER = ScopedValue.newInstance();

public void processWithContext(User user, Long requestId) throws Exception {
    // Bind context for this scope
    ScopedValue.where(CURRENT_USER, user).run(() -> {
        
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            
            // All forked tasks inherit the scoped value
            scope.fork(() -> {
                User currentUser = CURRENT_USER.get(); // Available!
                return processStep1(currentUser);
            });
            
            scope.fork(() -> {
                User currentUser = CURRENT_USER.get(); // Same user!
                return processStep2(currentUser);
            });
            
            scope.join();
            scope.throwIfFailed();
        }
    });
}
```

---

### Migration Path

#### Step 1: Identify Candidates (Week 1)
Look for patterns that would benefit:
- Multiple `CompletableFuture.supplyAsync()` calls
- Complex error handling with `.exceptionally()`
- Manual task cancellation
- Nested concurrent operations

#### Step 2: Convert High-Value Services (Week 2-3)
Priority services to convert:
1. **FeedService** - Multiple parallel data sources
2. **UserService** - Parallel profile data fetching
3. **MediaService** - Parallel media processing
4. **SearchService** - Multiple search strategies

#### Step 3: Create Reusable Patterns (Week 4)
Build utility classes:
```java
@Component
public class ConcurrencyUtils {
    
    public <T> List<T> executeAllAndCollect(List<Callable<T>> tasks) throws Exception {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            var subtasks = tasks.stream()
                .map(scope::fork)
                .toList();
            
            scope.join();
            scope.throwIfFailed();
            
            return subtasks.stream()
                .map(Subtask::get)
                .toList();
        }
    }
    
    public <T> T executeFirstSuccess(List<Callable<T>> tasks, Duration timeout) throws Exception {
        try (var scope = new StructuredTaskScope.ShutdownOnSuccess<T>()) {
            tasks.forEach(scope::fork);
            scope.joinUntil(Instant.now().plus(timeout));
            return scope.result();
        }
    }
}
```

---

### Performance Considerations

**Memory**:
- Structured tasks: Same low overhead as virtual threads (~1 KB)
- No additional memory cost compared to unstructured concurrency

**CPU**:
- Negligible overhead for scope management
- Better cache locality due to clearer task boundaries

**Latency**:
- Slightly faster due to optimized cancellation
- No waiting for orphaned tasks

---

### Monitoring & Debugging

**JFR Events**:
```java
// JFR automatically tracks structured task scopes
// View in Java Mission Control:
// - Scope creation/destruction
// - Task fork/join events
// - Exception propagation
```

**Custom Metrics**:
```java
@Component
public class StructuredConcurrencyMetrics {
    
    private final MeterRegistry registry;
    
    public <T> T executeWithMetrics(String scopeName, 
                                     Callable<T> operation) throws Exception {
        Timer.Sample sample = Timer.start(registry);
        
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            T result = operation.call();
            sample.stop(Timer.builder("structured.scope.duration")
                .tag("scope", scopeName)
                .tag("status", "success")
                .register(registry));
            return result;
        } catch (Exception e) {
            sample.stop(Timer.builder("structured.scope.duration")
                .tag("scope", scopeName)
                .tag("status", "failure")
                .register(registry));
            throw e;
        }
    }
}
```

---

### Testing Structured Concurrency

```java
@SpringBootTest
class StructuredConcurrencyTest {
    
    @Test
    void testParallelOperations() throws Exception {
        try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
            
            var task1 = scope.fork(() -> {
                Thread.sleep(100);
                return "result1";
            });
            
            var task2 = scope.fork(() -> {
                Thread.sleep(50);
                return "result2";
            });
            
            scope.join();
            scope.throwIfFailed();
            
            assertThat(task1.get()).isEqualTo("result1");
            assertThat(task2.get()).isEqualTo("result2");
        }
    }
    
    @Test
    void testFailurePropagation() {
        assertThrows(ExecutionException.class, () -> {
            try (var scope = new StructuredTaskScope.ShutdownOnFailure()) {
                
                scope.fork(() -> "success");
                scope.fork(() -> {
                    throw new RuntimeException("Intentional failure");
                });
                
                scope.join();
                scope.throwIfFailed(); // Should throw
            }
        });
    }
}
```

---

### Implementation Checklist

**Prerequisites**:
- [ ] Virtual Threads implemented (Phase 1-4)
- [ ] Java 23+ or Java 21+ with preview flags
- [ ] Team trained on structured concurrency concepts

**Phase 5.1: Evaluation (Week 1)**
- [ ] Review current concurrent code patterns
- [ ] Identify high-value conversion candidates
- [ ] Create proof of concept in one service
- [ ] Measure performance impact

**Phase 5.2: Implementation (Week 2-4)**
- [ ] Convert FeedService to structured concurrency
- [ ] Convert UserService to structured concurrency
- [ ] Convert MediaService to structured concurrency
- [ ] Create reusable utility classes
- [ ] Update error handling patterns

**Phase 5.3: Testing & Monitoring (Week 5)**
- [ ] Add unit tests for structured scopes
- [ ] Add integration tests
- [ ] Set up JFR monitoring
- [ ] Create custom metrics
- [ ] Load testing

**Phase 5.4: Documentation (Week 6)**
- [ ] Update code examples
- [ ] Create best practices guide
- [ ] Document migration patterns
- [ ] Training materials for team

---

### Summary: Virtual Threads + Structured Concurrency

**The Perfect Combination**:

1. **Virtual Threads** → Scale to millions of concurrent operations
2. **Structured Concurrency** → Manage those operations safely and clearly

**Result**: Production-ready concurrent code that is:
- ✅ Highly scalable (virtual threads)
- ✅ Safe and correct (structured concurrency)
- ✅ Easy to understand (clear scope boundaries)
- ✅ Easy to debug (proper task hierarchy)
- ✅ Resource efficient (automatic cleanup)

---

## 📚 References

### Virtual Threads
- [JEP 444: Virtual Threads](https://openjdk.org/jeps/444)
- [Spring Boot 3.2+ Virtual Threads](https://spring.io/blog/2023/09/09/all-together-now-spring-boot-3-2-graalvm-native-images-java-21-and-virtual-threads)
- [Virtual Threads Best Practices](https://docs.oracle.com/en/java/javase/21/core/virtual-threads.html)
- [Project Loom Documentation](https://wiki.openjdk.org/display/loom)
- [Virtual Threads in Action](https://inside.java/2023/04/28/virtual-threads-in-action/)

### Structured Concurrency
- [JEP 453: Structured Concurrency (Second Preview)](https://openjdk.org/jeps/453)
- [JEP 462: Structured Concurrency (Final)](https://openjdk.org/jeps/462)
- [Structured Concurrency Guide](https://docs.oracle.com/en/java/javase/21/core/structured-concurrency.html)
- [Java 21 Concurrency Updates](https://inside.java/2023/06/19/quality-heads-up/)

### ScopedValue (Companion Feature)
- [JEP 464: Scoped Values (Second Preview)](https://openjdk.org/jeps/464)
- [ScopedValue API Documentation](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/ScopedValue.html)

---

**Created**: November 15, 2025  
**Updated**: November 15, 2025 (Added Structured Concurrency)  
**Status**: Ready for Implementation  
**Priority**: 
- Phase 1-4 (Virtual Threads): HIGH - Immediate gains
- Phase 5 (Structured Concurrency): MEDIUM - After virtual threads stable

🚀 **Start with Virtual Threads (Phase 1) for instant 5-10x performance boost!**  
🔗 **Add Structured Concurrency (Phase 5) for safer, cleaner concurrent code!**


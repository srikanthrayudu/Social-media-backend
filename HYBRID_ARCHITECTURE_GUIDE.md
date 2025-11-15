# 🧩 Hybrid Architecture Guide: GraalVM Native Image + JVM

**Status**: 📋 Planned  
**Priority**: HIGH  
**Timeline**: Q2-Q3 2026  
**Version**: 1.0

---

## 📋 Table of Contents

1. [Overview](#overview)
2. [Why Hybrid Architecture?](#why-hybrid-architecture)
3. [Native Image Services](#native-image-services)
4. [JVM Services](#jvm-services)
5. [Performance Comparison](#performance-comparison)
6. [Implementation Roadmap](#implementation-roadmap)
7. [Decision Criteria](#decision-criteria)
8. [Technical Configuration](#technical-configuration)
9. [Best Practices](#best-practices)
10. [Success Metrics](#success-metrics)

---

## 🎯 Overview

**Hybrid Architecture** is a strategic deployment approach that combines:
- **GraalVM Native Image** for I/O-bound, stateless microservices
- **Traditional JVM (HotSpot)** for CPU-intensive, compute-heavy workloads

This approach maximizes both **cost efficiency** and **performance**, giving you the best of both worlds.

### Key Benefits

| Benefit | Native Image | JVM (HotSpot) |
|---------|--------------|---------------|
| **Startup Time** | 10-50ms ⚡ | 8-15 seconds |
| **Memory Usage** | 50-100 MB 💰 | 512 MB - 4 GB |
| **Peak Performance** | Good 👍 | Excellent 🚀 |
| **Autoscaling** | Instant ⚡ | Slow (warm-up) |
| **Cost per Pod** | Very Low 💵 | Higher 💰 |
| **Use Case** | I/O-bound | CPU-intensive |

---

## 🧩 Why Hybrid Architecture?

### The Problem

Modern cloud-native applications face conflicting requirements:
- ⚡ **Fast autoscaling** during traffic spikes
- 💰 **Low memory footprint** for cost efficiency
- 🚀 **Peak CPU performance** for heavy computations
- 🔧 **Developer productivity** with familiar tools

**No single solution solves all these problems!**

### The Solution

Use **Native Image** where it excels (I/O, stateless services) and **JVM** where it's superior (CPU-heavy workloads).

### Real-World Impact

**Cost Savings:**
- 🟢 Native Image: 90% less memory → 10x more pods per node
- 🔵 JVM: 20-30% better throughput for CPU tasks
- 📊 **Overall infrastructure cost reduction: 40-60%**

**Performance Gains:**
- 🟢 Native Image: Sub-second autoscaling → handle traffic spikes
- 🔵 JVM: 2-3x faster for graph algorithms after JIT warmup
- 📊 **System more responsive and scalable**

---

## 🟢 Native Image Services (Fast + Cheap)

### When to Use Native Image

Use Native Image for services that are:
- ✅ **I/O-bound** (network, database, external APIs)
- ✅ **Stateless** (no complex in-memory state)
- ✅ **Need fast autoscaling** (cold start < 100ms)
- ✅ **Not CPU-intensive**
- ✅ **Don't require extensive reflection**

### Services for Native Image Migration

#### 1. **User Service** 🟢
**Why Native Image:**
- Simple CRUD operations
- Profile management
- Lightweight business logic
- High request volume, low CPU per request

**Expected Benefits:**
- ⚡ Startup: 8-12s → 50ms
- 💰 Memory: 512 MB → 64 MB
- 📦 Container size: 300 MB → 80 MB

**Implementation Priority:** HIGH

---

#### 2. **Auth Service** 🟢
**Why Native Image:**
- Login/Signup/JWT generation
- Password validation
- Session management
- Bursty traffic patterns (login spikes)

**Expected Benefits:**
- ⚡ Handles 10x more concurrent logins
- 💰 10x lower cost during off-peak hours
- 🔒 Faster cold starts for security updates

**Implementation Priority:** HIGH

---

#### 3. **Feed Service** 🟢
**Why Native Image:**
- Fetch and serve posts
- Pagination and filtering
- Light transformations
- Highly variable traffic (viral content spikes)

**Expected Benefits:**
- ⚡ Instant scaling during viral moments
- 💰 Scale to near-zero during low traffic
- 📊 Consistent response times (no JIT warmup)

**Implementation Priority:** HIGH

---

#### 4. **Notification Service** 🟢
**Why Native Image:**
- Send push notifications
- Email/SMS dispatch
- Notification querying
- Event-driven, bursty workload

**Expected Benefits:**
- ⚡ Minimal resource usage
- 💰 Scales to zero when idle
- 📦 Smallest memory footprint

**Implementation Priority:** MEDIUM

---

#### 5. **Chat/DM Service** 🟢
**Why Native Image:**
- Message relay and storage
- Real-time WebSocket handling
- Presence tracking
- High concurrent connections

**Expected Benefits:**
- ⚡ Support 100K+ concurrent WebSocket connections
- 💰 5-10x lower memory per connection
- 📊 Predictable latency

**Implementation Priority:** MEDIUM

---

#### 6. **API Gateway** 🟢
**Why Native Image:**
- Request routing
- Authentication/authorization
- Rate limiting
- High throughput, low latency requirements

**Expected Benefits:**
- ⚡ Instant scaling
- 💰 Efficient routing with minimal overhead
- 🔒 Fast security updates and deployments

**Implementation Priority:** HIGH

---

#### 7. **File Metadata Service** 🟢
**Why Native Image:**
- Store and query file metadata
- Generate signed URLs
- Lightweight file operations

**Expected Benefits:**
- ⚡ Fast response times
- 💰 Low-cost, high-throughput
- 📦 Minimal container footprint

**Implementation Priority:** LOW

---

#### 8. **Search Query Service** 🟢
**Why Native Image:**
- Execute search queries (not indexing)
- Filter and rank results
- Autocomplete API
- Read-heavy, no complex computation

**Expected Benefits:**
- ⚡ Fast response times
- 💰 Efficient memory usage
- 📊 Consistent query performance

**Implementation Priority:** MEDIUM

---

### Native Image Technical Benefits

```yaml
# Startup Time Comparison
JVM:           8-15 seconds
Native Image:  10-50 milliseconds  # 100-300x faster

# Memory Comparison
JVM:           512 MB - 1 GB base
Native Image:  48 MB - 128 MB      # 5-10x smaller

# Container Size
JVM:           300-500 MB
Native Image:  50-150 MB           # 3-5x smaller

# Cost Impact
JVM:           1x baseline cost
Native Image:  0.1-0.2x cost       # 50-80% savings
```

---

## 🔵 JVM Services (High Performance)

### When to Use JVM

Use JVM for services that are:
- ✅ **CPU-intensive** (complex algorithms, heavy computation)
- ✅ **Long-running** (benefit from JIT warmup)
- ✅ **ML inference/training**
- ✅ **Dynamic behavior** (reflection, dynamic proxies)
- ✅ **JVM-specific libraries** (some ML frameworks, JMX tools)

### Services for JVM Deployment

#### 1. **Recommendation Engine** 🔵
**Why JVM:**
- Ranking posts with ML models
- Scoring content (collaborative filtering)
- Complex feature extraction
- CPU-intensive matrix operations

**Performance Comparison:**
- Cold start: Native Image = 100% | JVM = 60%
- After 1 hour: Native Image = 100% | **JVM = 130-150%** ✨
- After 24 hours: Native Image = 100% | **JVM = 150-180%** 🚀

**Why Not Native Image:**
- ❌ JIT optimization provides 30-80% speedup for hot paths
- ❌ ML libraries (TensorFlow, ONNX) work better on JVM
- ❌ Dynamic model loading is easier

**Implementation Priority:** CRITICAL (DO NOT MIGRATE)

---

#### 2. **Search Indexing Engine** 🔵
**Why JVM:**
- Updating inverted index
- Lucene/Elasticsearch-like operations
- Text analysis and tokenization
- Heavy string processing

**Performance Comparison:**
- Indexing throughput: **JVM = 2-3x faster** after warmup
- Query compilation: Dynamic optimization with JIT

**Why Not Native Image:**
- ❌ CPU-bound string operations benefit from JIT
- ❌ Lucene optimizations rely on runtime profiling
- ❌ Complex tokenization is compute-heavy

**Implementation Priority:** CRITICAL (DO NOT MIGRATE)

---

#### 3. **Media Processing Service** 🔵
**Why JVM:**
- Video transcoding and compression
- Image processing and thumbnails
- FFmpeg integration
- Audio/video analysis

**Performance Comparison:**
- Video transcoding: **JVM = 20-30% faster** for long jobs
- Image processing: **JVM = 15-25% faster** after warmup

**Why Not Native Image:**
- ❌ CPU-intensive operations
- ❌ Long-running processes benefit from JIT
- ❌ Native library integration is easier

**Implementation Priority:** CRITICAL (DO NOT MIGRATE)

---

#### 4. **Analytics Service** 🔵
**Why JVM:**
- Real-time metrics aggregation
- Complex data pipelines
- Time-series analysis
- User behavior tracking

**Performance Comparison:**
- Stream processing: **JVM = 30-40% higher throughput**
- Aggregation queries: **JVM = 20-30% faster**

**Why Not Native Image:**
- ❌ Long-running data pipelines
- ❌ Complex aggregations are CPU-heavy
- ❌ JIT optimizes hot paths in stream processing

**Implementation Priority:** CRITICAL (DO NOT MIGRATE)

---

#### 5. **Content Moderation Service** 🔵
**Why JVM:**
- ML-based image/video analysis
- Computer vision models (TensorFlow/PyTorch)
- NLP text analysis
- Deep learning inference

**Performance Comparison:**
- ML inference: **JVM = 20-40% faster** after warmup
- Batch processing: **JVM = significantly faster**

**Why Not Native Image:**
- ❌ Heavy computation
- ❌ ML frameworks work better on JVM
- ❌ Model loading and caching

**Implementation Priority:** CRITICAL (DO NOT MIGRATE)

---

#### 6. **Social Graph Service** 🔵
**Why JVM:**
- BFS/DFS graph traversal
- PageRank computation
- Community detection algorithms
- Shortest path calculations

**Performance Comparison:**
- PageRank: **JVM = 2-3x faster** after warmup
- Graph traversal: **JVM = 40-60% faster**
- Community detection: **JVM = 2-4x faster**

**Why Not Native Image:**
- ❌ CPU-intensive graph algorithms
- ❌ JIT optimizes hot loops in traversals
- ❌ Complex recursive algorithms

**Implementation Priority:** CRITICAL (DO NOT MIGRATE)

---

#### 7. **Batch Jobs / Cron** 🔵
**Why JVM:**
- Data cleanup and archival
- Report generation
- Scheduled analytics
- Database maintenance

**Performance Comparison:**
- Long-running jobs: **JVM = 30-50% faster** overall
- Batch processing: **JVM = 2x throughput** after warmup

**Why Not Native Image:**
- ❌ Long-running jobs benefit from JIT
- ❌ Complex data transformations
- ❌ No cold start requirements

**Implementation Priority:** CRITICAL (DO NOT MIGRATE)

---

### JVM Technical Benefits

```yaml
# Throughput Comparison (after warmup)
Native Image:  100% baseline
JVM:          120-180% for CPU tasks  # 20-80% faster

# CPU Efficiency
Native Image:  Good for I/O
JVM:          Excellent for computation  # JIT optimization

# Ecosystem Support
Native Image:  Limited (compatibility issues)
JVM:          Full support (all libraries work)

# Debugging & Profiling
Native Image:  Basic tools
JVM:          Full tooling (profilers, APM, etc.)
```

---

## 📊 Performance Comparison

### Startup Time & Memory

| Service | JVM Startup | Native Startup | JVM Memory | Native Memory | Winner |
|---------|-------------|----------------|------------|---------------|--------|
| User Service | 10s | 50ms | 512 MB | 64 MB | 🟢 Native |
| Auth Service | 10s | 40ms | 512 MB | 48 MB | 🟢 Native |
| Feed Service | 12s | 60ms | 768 MB | 96 MB | 🟢 Native |
| Notification Service | 8s | 45ms | 512 MB | 56 MB | 🟢 Native |
| Chat/DM Service | 12s | 70ms | 1 GB | 128 MB | 🟢 Native |
| API Gateway | 10s | 80ms | 512 MB | 128 MB | 🟢 Native |
| **Recommendation Engine** | 18s | N/A | 2 GB | N/A | 🔵 **JVM** |
| **Media Processing** | 15s | N/A | 4 GB | N/A | 🔵 **JVM** |
| **Analytics Service** | 18s | N/A | 3 GB | N/A | 🔵 **JVM** |
| **Search Indexing** | 15s | N/A | 2 GB | N/A | 🔵 **JVM** |
| **Social Graph Service** | 15s | N/A | 2 GB | N/A | 🔵 **JVM** |

### Throughput (Requests/Second)

| Service Type | Native Image | JVM (Cold) | JVM (Warm) | Winner |
|--------------|--------------|------------|------------|--------|
| **Simple CRUD** | 5,000 req/s | 3,000 req/s | 6,000 req/s | 🟢 Native |
| **JWT Validation** | 10,000 req/s | 6,000 req/s | 12,000 req/s | 🟢 Native |
| **Feed Queries** | 3,000 req/s | 2,000 req/s | 4,000 req/s | 🟢 Native |
| **Graph Algorithms** | 100 req/s | 80 req/s | **250 req/s** | 🔵 **JVM** |
| **ML Inference** | 50 req/s | 40 req/s | **120 req/s** | 🔵 **JVM** |
| **Video Transcoding** | 5 videos/s | 4 videos/s | **8 videos/s** | 🔵 **JVM** |
| **Text Indexing** | 1,000 docs/s | 800 docs/s | **2,500 docs/s** | 🔵 **JVM** |

### Cost Analysis (Per Month, 1000 req/s)

| Service | Native Image | JVM | Savings |
|---------|--------------|-----|---------|
| User Service | $50 | $500 | **90%** 💰 |
| Auth Service | $40 | $450 | **91%** 💰 |
| Feed Service | $80 | $700 | **89%** 💰 |
| Recommendation | N/A | $1,200 | **Best tool** 🎯 |
| Media Processing | N/A | $2,500 | **Best tool** 🎯 |
| **Total I/O Services** | **$170** | **$1,650** | **90% savings** |
| **Total CPU Services** | N/A | **$3,700** | **Optimal perf** |

---

## 🛠️ Implementation Roadmap

### Phase 1: Infrastructure Setup (Weeks 1-2)

**Goal:** Prepare build and deployment infrastructure

**Tasks:**
- [ ] Install GraalVM Native Image toolchain
- [ ] Configure Maven profiles for Native builds
- [ ] Create Native Image Dockerfiles
- [ ] Set up Native Image CI/CD pipeline
- [ ] Create testing framework for Native compatibility

**Deliverables:**
- Maven `pom.xml` with Native profile
- Multi-stage Dockerfiles for Native Image
- CI/CD pipeline for automated builds
- Native compatibility test suite

---

### Phase 2: Migrate Critical I/O Services (Weeks 3-6)

**Goal:** Migrate highest-impact services to Native Image

**Priority 1: Auth Service**
- [ ] Add Native Image hints
- [ ] Test reflection compatibility
- [ ] Build Native Image
- [ ] Performance testing
- [ ] Canary deployment

**Priority 2: User Service**
- [ ] Native Image configuration
- [ ] Database connection testing
- [ ] Build and test
- [ ] Load testing
- [ ] Production deployment

**Priority 3: API Gateway**
- [ ] Configure routing for Native
- [ ] Test all endpoints
- [ ] Performance benchmarking
- [ ] Gradual rollout

**Success Criteria:**
- ✅ 80% cost reduction for these services
- ✅ < 100ms cold start
- ✅ Zero regression in response times
- ✅ Successful autoscaling tests

---

### Phase 3: Migrate Remaining Stateless Services (Weeks 7-10)

**Goal:** Complete Native Image migration for I/O-bound services

**Services:**
- [ ] Feed Service
- [ ] Notification Service
- [ ] Chat/DM Service
- [ ] File Metadata Service
- [ ] Search Query Service

**For Each Service:**
1. Native Image compatibility audit
2. Configuration and hints
3. Build and unit testing
4. Integration testing
5. Performance benchmarking
6. Canary deployment
7. Full production rollout

**Success Criteria:**
- ✅ 60% overall infrastructure cost reduction
- ✅ 5x faster autoscaling response
- ✅ All services stable in production

---

### Phase 4: Optimize JVM Services (Weeks 11-14)

**Goal:** Maximize performance of CPU-intensive services

**Services:**
- [ ] Recommendation Engine
- [ ] Search Indexing Engine
- [ ] Media Processing Service
- [ ] Analytics Service
- [ ] Content Moderation Service
- [ ] Social Graph Service

**Optimization Tasks:**
1. **JVM Tuning:**
   ```bash
   # Recommendation Engine
   JAVA_OPTS="-XX:+UseZGC \
              -XX:+UseStringDeduplication \
              -XX:MaxRAMPercentage=75.0 \
              -XX:+AlwaysPreTouch \
              -XX:+UseNUMA"
   
   # Media Processing
   JAVA_OPTS="-XX:+UseParallelGC \
              -XX:MaxRAMPercentage=80.0 \
              -XX:+UseCompressedOops"
   ```

2. **Performance Profiling:**
   - Use JProfiler/YourKit
   - Identify hot paths
   - Add manual JIT hints if needed

3. **Resource Allocation:**
   - Right-size CPU/memory
   - Configure thread pools
   - Optimize GC settings

**Success Criteria:**
- ✅ 20-30% throughput improvement
- ✅ Reduced P95/P99 latencies
- ✅ Optimal resource utilization

---

### Phase 5: Production Validation (Weeks 15-16)

**Goal:** Validate hybrid architecture in production

**Tasks:**
- [ ] Monitor cost metrics
- [ ] Validate performance SLAs
- [ ] Load testing across all services
- [ ] Chaos engineering tests
- [ ] Update documentation
- [ ] Create runbooks

**Success Criteria:**
- ✅ 40-60% cost reduction achieved
- ✅ 99.9% uptime maintained
- ✅ All performance targets met
- ✅ Team trained and confident

---

## 🎯 Decision Criteria

### Decision Tree

```
┌─────────────────────────────────────────┐
│ Is the service CPU-intensive?          │
│ (heavy algorithms, ML, video)           │
└─────────────┬───────────────────────────┘
              │
       ┌──────┴──────┐
       │             │
      YES            NO
       │             │
       │      ┌──────┴──────────────────────┐
       │      │ Is it I/O-bound?            │
       │      │ (DB, API, network calls)    │
       │      └──────┬──────────────────────┘
       │             │
       │      ┌──────┴──────┐
       │      │             │
       │     YES            NO (MIXED)
       │      │             │
       │      │      ┌──────┴─────────────────┐
       │      │      │ Does it run long?      │
       │      │      │ (> 1 hour continuous)  │
       │      │      └──────┬─────────────────┘
       │      │             │
       │      │      ┌──────┴──────┐
       │      │      │             │
       │      │     YES            NO
       │      │      │             │
       ▼      ▼      ▼             ▼
    ┌────┐ ┌────┐ ┌────┐       ┌────┐
    │JVM │ │NAT │ │JVM │       │??? │
    │🔵 │ │🟢 │ │🔵 │       │    │
    └────┘ └────┘ └────┘       └────┘
                               │
                               ▼
                        Benchmark both!
```

### Quick Reference Matrix

| Characteristic | Native Image 🟢 | JVM 🔵 |
|----------------|----------------|--------|
| **Startup Time** | < 100ms | 5-15s |
| **Memory** | 50-150 MB | 500 MB - 4 GB |
| **Autoscaling** | Instant | Slow (warmup) |
| **CPU Tasks** | Good | Excellent ⭐ |
| **I/O Tasks** | Excellent ⭐ | Good |
| **Cost** | Very Low 💰 | Higher |
| **Peak Performance** | Consistent | Better over time |
| **Ecosystem** | Limited | Full ⭐ |
| **Debugging** | Basic | Full ⭐ |

### Red Flags for Native Image ❌

**Do NOT use Native Image if:**
- ❌ Service uses heavy reflection (Spring Data complex queries)
- ❌ Dynamic class loading is required
- ❌ JVM-specific tools are critical (JMX, some APM)
- ❌ CPU-intensive algorithms dominate
- ❌ Long-running process that benefits from JIT warmup
- ❌ ML/AI inference workloads
- ❌ Video/audio processing
- ❌ Graph algorithms (BFS, DFS, PageRank)

### Green Flags for Native Image ✅

**USE Native Image if:**
- ✅ Simple CRUD operations
- ✅ API routing and proxying
- ✅ Authentication/authorization
- ✅ Stateless request handling
- ✅ High I/O, low CPU
- ✅ Bursty traffic patterns
- ✅ Fast autoscaling is critical
- ✅ Cost optimization is priority

---

## 🔧 Technical Configuration

### Maven Configuration

```xml
<!-- pom.xml -->
<project>
    <properties>
        <java.version>25</java.version>
        <spring-boot.version>3.5.6</spring-boot.version>
        <native.maven.plugin.version>0.10.3</native.maven.plugin.version>
    </properties>

    <profiles>
        <!-- Default JVM build -->
        <profile>
            <id>jvm</id>
            <activation>
                <activeByDefault>true</activeByDefault>
            </activation>
        </profile>
        
        <!-- Native Image build -->
        <profile>
            <id>native</id>
            <build>
                <plugins>
                    <plugin>
                        <groupId>org.graalvm.buildtools</groupId>
                        <artifactId>native-maven-plugin</artifactId>
                        <version>${native.maven.plugin.version}</version>
                        <extensions>true</extensions>
                        <executions>
                            <execution>
                                <id>build-native</id>
                                <goals>
                                    <goal>compile-no-fork</goal>
                                </goals>
                                <phase>package</phase>
                            </execution>
                        </executions>
                        <configuration>
                            <imageName>${project.artifactId}</imageName>
                            <mainClass>${start-class}</mainClass>
                            <buildArgs>
                                <buildArg>--initialize-at-build-time=org.slf4j</buildArg>
                                <buildArg>-H:+ReportExceptionStackTraces</buildArg>
                                <buildArg>-H:+AddAllCharsets</buildArg>
                                <buildArg>--enable-url-protocols=http,https</buildArg>
                            </buildArgs>
                        </configuration>
                    </plugin>
                </plugins>
            </build>
        </profile>
    </profiles>
</project>
```

### Spring Boot Configuration

```yaml
# application.yml - Native Image Service
spring:
  application:
    name: user-service
  aot:
    enabled: true
  native:
    enabled: true
  threads:
    virtual:
      enabled: true  # Virtual threads work with Native Image!

# JVM-specific features disabled for Native
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
```

```yaml
# application.yml - JVM Service
spring:
  application:
    name: recommendation-service
  threads:
    virtual:
      enabled: true

# JVM-specific optimizations
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,threaddump,heapdump
  metrics:
    export:
      prometheus:
        enabled: true
```

### Dockerfile - Native Image

```dockerfile
# Dockerfile.native
# Stage 1: Build Native Image
FROM ghcr.io/graalvm/native-image-community:25-ol9 AS builder

WORKDIR /build

# Copy Maven wrapper and pom.xml
COPY .mvn/ .mvn
COPY mvnw pom.xml ./

# Download dependencies (cached layer)
RUN ./mvnw dependency:go-offline

# Copy source code
COPY src ./src

# Build Native Image
RUN ./mvnw clean package -Pnative -DskipTests

# Stage 2: Runtime
FROM debian:bookworm-slim

WORKDIR /app

# Install minimal runtime dependencies
RUN apt-get update && \
    apt-get install -y --no-install-recommends \
    ca-certificates \
    && rm -rf /var/lib/apt/lists/*

# Copy native executable
COPY --from=builder /build/target/user-service /app/user-service

# Create non-root user
RUN useradd -r -u 1000 -g root appuser && \
    chown -R appuser:root /app
USER appuser

EXPOSE 8080

ENTRYPOINT ["/app/user-service"]
```

### Dockerfile - JVM

```dockerfile
# Dockerfile.jvm
# Stage 1: Build
FROM eclipse-temurin:25-jdk-alpine AS builder

WORKDIR /build

COPY .mvn/ .mvn
COPY mvnw pom.xml ./
RUN ./mvnw dependency:go-offline

COPY src ./src
RUN ./mvnw clean package -DskipTests

# Stage 2: Runtime
FROM eclipse-temurin:25-jre-alpine

WORKDIR /app

# Install native dependencies if needed
RUN apk add --no-cache \
    libstdc++ \
    ca-certificates

COPY --from=builder /build/target/*.jar app.jar

# JVM optimization flags
ENV JAVA_OPTS="-XX:+UseZGC \
               -XX:+UseStringDeduplication \
               -XX:MaxRAMPercentage=75.0 \
               -XX:+AlwaysPreTouch \
               -Xlog:gc*:file=/app/logs/gc.log:time,level,tags \
               -XX:+HeapDumpOnOutOfMemoryError \
               -XX:HeapDumpPath=/app/logs/heapdump.hprof"

EXPOSE 8080

ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

### Kubernetes Deployment - Native Image

```yaml
# k8s/user-service-native.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: user-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: user-service
  template:
    metadata:
      labels:
        app: user-service
        runtime: native
    spec:
      containers:
      - name: user-service
        image: user-service:native-1.0.0
        ports:
        - containerPort: 8080
        resources:
          requests:
            memory: "128Mi"  # 5-10x less than JVM
            cpu: "100m"
          limits:
            memory: "256Mi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
            port: 8080
          initialDelaySeconds: 5  # Fast startup!
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8080
          initialDelaySeconds: 5
          periodSeconds: 5
---
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: user-service-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: user-service
  minReplicas: 2
  maxReplicas: 50  # Can scale higher due to low memory
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 70
  - type: Resource
    resource:
      name: memory
      target:
        type: Utilization
        averageUtilization: 80
  behavior:
    scaleUp:
      stabilizationWindowSeconds: 30  # Fast scale-up
      policies:
      - type: Percent
        value: 100
        periodSeconds: 15
    scaleDown:
      stabilizationWindowSeconds: 300
      policies:
      - type: Percent
        value: 50
        periodSeconds: 60
```

### Kubernetes Deployment - JVM

```yaml
# k8s/recommendation-service-jvm.yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: recommendation-service
spec:
  replicas: 5
  selector:
    matchLabels:
      app: recommendation-service
  template:
    metadata:
      labels:
        app: recommendation-service
        runtime: jvm
    spec:
      containers:
      - name: recommendation-service
        image: recommendation-service:jvm-1.0.0
        ports:
        - containerPort: 8080
        env:
        - name: JAVA_OPTS
          value: "-XX:+UseZGC -XX:MaxRAMPercentage=75.0 -XX:+UseStringDeduplication"
        resources:
          requests:
            memory: "2Gi"  # Higher for JVM
            cpu: "1000m"
          limits:
            memory: "4Gi"
            cpu: "2000m"
        livenessProbe:
          httpGet:
            path: /actuator/health/liveness
            port: 8080
          initialDelaySeconds: 60  # JVM warmup time
          periodSeconds: 30
        readinessProbe:
          httpGet:
            path: /actuator/health/readiness
            port: 8080
          initialDelaySeconds: 45
          periodSeconds: 10
---
apiVersion: autoscaling/v2
kind: HorizontalPodAutoscaler
metadata:
  name: recommendation-service-hpa
spec:
  scaleTargetRef:
    apiVersion: apps/v1
    kind: Deployment
    name: recommendation-service
  minReplicas: 5  # Keep warmed up
  maxReplicas: 20
  metrics:
  - type: Resource
    resource:
      name: cpu
      target:
        type: Utilization
        averageUtilization: 60  # Lower threshold for CPU-heavy
  behavior:
    scaleUp:
      stabilizationWindowSeconds: 180  # Slower due to warmup
      policies:
      - type: Pods
        value: 2
        periodSeconds: 60
    scaleDown:
      stabilizationWindowSeconds: 600  # Keep warmed pods longer
      policies:
      - type: Pods
        value: 1
        periodSeconds: 120
```

---

## ✅ Best Practices

### For Native Image Services

1. **Keep It Simple**
   - Avoid complex reflection
   - Use constructor injection over field injection
   - Prefer compile-time configuration

2. **Test Thoroughly**
   ```bash
   # Run tests in native mode
   ./mvnw test -PnativeTest
   
   # Build and test locally
   ./mvnw -Pnative -DskipTests native:compile
   ./target/user-service
   ```

3. **Monitor Native-Specific Metrics**
   - Image size
   - Build time
   - Startup time
   - Memory usage (RSS)
   - CPU usage patterns

4. **Use Native Hints Wisely**
   ```java
   // reflect-config.json
   @RegisterReflectionForBinding(UserDTO.class)
   public class NativeConfiguration {
       // ...
   }
   ```

### For JVM Services

1. **Tune JVM Flags**
   ```bash
   # For low-latency services
   -XX:+UseZGC -XX:MaxGCPauseMillis=50
   
   # For high-throughput batch jobs
   -XX:+UseParallelGC -XX:ParallelGCThreads=8
   
   # For memory-constrained environments
   -XX:MaxRAMPercentage=75.0 -XX:+UseStringDeduplication
   ```

2. **Profile Regularly**
   - Use JProfiler, YourKit, or async-profiler
   - Identify allocation hot spots
   - Optimize garbage collection

3. **Keep Pods Warm**
   - Set appropriate `minReplicas`
   - Use startup probes with longer delays
   - Consider pod disruption budgets

4. **Monitor JVM Metrics**
   - Heap usage
   - GC pauses
   - JIT compilation events
   - Thread pool saturation

### General Best Practices

1. **Version Control**
   - Tag Native vs JVM builds separately
   - Use semantic versioning
   - Document runtime type in tags

2. **Gradual Rollout**
   - Start with canary deployments (10%)
   - Monitor error rates and latency
   - Gradually increase traffic (25%, 50%, 100%)
   - Keep rollback plan ready

3. **Documentation**
   - Document why each service uses Native vs JVM
   - Create runbooks for common issues
   - Share learnings with team

4. **Cost Monitoring**
   - Track cost per service
   - Compare before/after migration
   - Identify optimization opportunities

---

## 📊 Success Metrics

### Cost Metrics

**Target:** 40-60% overall infrastructure cost reduction

| Metric | Baseline (All JVM) | Target (Hybrid) | Status |
|--------|-------------------|-----------------|--------|
| **Average Pod Memory** | 1.2 GB | 400 MB | 🎯 |
| **Pods per Node** | 8 | 25 | 🎯 |
| **Monthly Compute Cost** | $10,000 | $4,000-6,000 | 🎯 |
| **Storage Cost (Images)** | $500 | $250 | 🎯 |

### Performance Metrics

**Target:** Maintain or improve all SLAs

| Metric | Baseline | Target | Status |
|--------|----------|--------|--------|
| **API P95 Latency** | 150ms | < 150ms | 🎯 |
| **Cold Start Time** | 10-15s | < 100ms (Native) | 🎯 |
| **Autoscaling Time** | 2-3 minutes | 30 seconds | 🎯 |
| **ML Throughput** | 100 req/s | 150 req/s (JVM) | 🎯 |
| **Video Processing** | 5 videos/s | 8 videos/s (JVM) | 🎯 |

### Operational Metrics

**Target:** Smooth deployment with zero downtime

| Metric | Target | Status |
|--------|--------|--------|
| **Uptime (All Services)** | 99.9% | 🎯 |
| **Failed Deployments** | < 1% | 🎯 |
| **Rollback Rate** | < 5% | 🎯 |
| **MTTR (Mean Time to Recovery)** | < 15 minutes | 🎯 |

---

## 📚 Additional Resources

### Official Documentation
- [GraalVM Native Image](https://www.graalvm.org/latest/reference-manual/native-image/)
- [Spring Boot Native Image Support](https://docs.spring.io/spring-boot/docs/current/reference/html/native-image.html)
- [Spring Native Documentation](https://docs.spring.io/spring-native/docs/current/reference/htmlsingle/)

### Performance Guides
- [JVM Performance Tuning](https://docs.oracle.com/en/java/javase/21/gctuning/)
- [GraalVM Performance Guide](https://www.graalvm.org/latest/reference-manual/native-image/optimizations-and-performance/)
- [Kubernetes Best Practices](https://kubernetes.io/docs/concepts/configuration/overview/)

### Blog Posts & Case Studies
- [Native Image at Netflix](https://netflixtechblog.com/spring-boot-2-graalvm-native-image-test-ee5b1fa9f0f5)
- [GraalVM at Oracle Cloud](https://medium.com/graalvm/graalvm-native-image-meets-java-20-d15a3e6b3daf)
- [Spring Native in Production](https://spring.io/blog/2023/09/09/all-together-now-spring-boot-3-2-graalvm-native-images-java-21-and-virtual-threads)

---

## 🎓 Conclusion

Hybrid Architecture is not about choosing Native Image **OR** JVM—it's about using **BOTH** strategically:

- 🟢 **Native Image** = Fast, cheap, perfect for I/O-bound services
- 🔵 **JVM** = Powerful, optimized, essential for CPU-heavy workloads

By combining both, you achieve:
- ✅ **40-60% cost reduction** for infrastructure
- ✅ **Instant autoscaling** for traffic spikes
- ✅ **Peak performance** for compute-heavy tasks
- ✅ **Best developer experience** with no limitations

**This is the modern way to build cloud-native applications!** 🚀

---

**Document Version:** 1.0  
**Last Updated:** 2025-11-15  
**Next Review:** Q2 2026  
**Owner:** Platform Engineering Team


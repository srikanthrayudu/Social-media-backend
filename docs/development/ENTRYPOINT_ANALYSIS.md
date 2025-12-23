# Entrypoint Analysis - All Services

**Date:** December 23, 2025

## Current Entrypoint Configuration

| Service | Entrypoint Type | Command | JVM Options Support |
|---------|----------------|---------|---------------------|
| **api-gateway** | CMD | `sh -c "java $JAVA_OPTS -jar /app/app.jar"` | ✅ Yes (JAVA_OPTS) |
| **auth-service** | ENTRYPOINT | `/entrypoint.sh` → `java -jar /app/app.jar` | ❌ No |
| **comment-service** | ENTRYPOINT | `sh -c "java $JAVA_OPTS -jar app.jar"` | ✅ Yes (JAVA_OPTS) |
| **feed-service** | ENTRYPOINT | `/entrypoint.sh` → `java -jar /app/app.jar` | ❌ No |
| **media-service** | ENTRYPOINT | `/entrypoint.sh` → `java -jar /app/app.jar` | ❌ No |
| **messaging-service** | ENTRYPOINT | `/entrypoint.sh` → `java -jar /app/app.jar` | ❌ No |
| **social-graph-service** | ENTRYPOINT | `java -jar app.jar` | ❌ No |
| **user-service** | ENTRYPOINT | `/entrypoint.sh` → `java -jar /app/app.jar` | ❌ No |

## Issues Found

### Issue 1: Inconsistent Entrypoint Styles
Three different patterns:
1. **CMD with JAVA_OPTS** (api-gateway, comment-service) ✅ Best
2. **ENTRYPOINT with script** (auth, feed, media, messaging, user) ⚠️ No JVM options
3. **Direct ENTRYPOINT** (social-graph) ⚠️ No JVM options, no flexibility

### Issue 2: Missing JVM Options Support
5 services (auth, feed, media, messaging, user) cannot accept runtime JVM options like:
- `-Xmx512m` (max heap)
- `-Xms256m` (min heap)
- `-XX:+UseG1GC` (GC algorithm)
- Custom flags for debugging, profiling, etc.

### Issue 3: Unnecessary Entrypoint Scripts
Creating `/entrypoint.sh` file is unnecessary when we can use shell form directly.

### Issue 4: Path Inconsistency
- Most services: `/app/app.jar`
- comment-service, social-graph: `app.jar` (relative path)

## Recommended Standard

All services should use this pattern:

```dockerfile
# Set JVM options with sensible defaults
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"

# Use ENTRYPOINT with shell form to allow JAVA_OPTS override
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
```

### Why This Pattern?

✅ **JVM Options Support** - Can override at runtime  
✅ **Container-aware** - Uses container memory limits  
✅ **Flexible** - Can pass custom flags  
✅ **Consistent** - Same pattern across all services  
✅ **No extra files** - No need for entrypoint scripts  

## Detailed Analysis

### Pattern 1: CMD with JAVA_OPTS ✅ (Best)

**api-gateway:**
```dockerfile
ENV JAVA_OPTS=""
CMD ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]
```

**comment-service:**
```dockerfile
ENV JAVA_OPTS="-XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -XX:+UseG1GC"
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar app.jar"]
```

**Pros:**
- Supports JVM options override
- Flexible configuration
- Container-aware defaults (comment-service)

**Cons:**
- api-gateway has empty JAVA_OPTS (should have defaults)
- Path inconsistency

### Pattern 2: ENTRYPOINT with Script ⚠️

**auth, feed, media, messaging, user services:**
```dockerfile
RUN printf '#!/bin/sh\nexec java -jar /app/app.jar\n' > /entrypoint.sh \
 && chmod +x /entrypoint.sh
ENTRYPOINT ["/entrypoint.sh"]
```

**Pros:**
- Clean, separate script
- Uses `exec` (proper signal handling)

**Cons:**
- ❌ No JVM options support
- ❌ Cannot override at runtime
- ❌ Extra layer in image
- ❌ More complex than necessary

### Pattern 3: Direct ENTRYPOINT ⚠️

**social-graph-service:**
```dockerfile
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Pros:**
- Simple, direct
- Proper signal handling

**Cons:**
- ❌ No JVM options support
- ❌ Cannot add flags at runtime
- ❌ Relative path (should be absolute)

## Runtime Override Examples

### Current State

**Services with JAVA_OPTS support (2):**
```bash
# api-gateway
podman run -e JAVA_OPTS="-Xmx512m -Xms256m" api-gateway

# comment-service
podman run -e JAVA_OPTS="-Xmx1g -XX:+HeapDumpOnOutOfMemoryError" comment-service
```

**Services without JAVA_OPTS support (6):**
```bash
# These DON'T work - options are ignored
podman run -e JAVA_OPTS="-Xmx512m" auth-service  # ❌ Ignored
podman run -e JAVA_OPTS="-Xmx512m" user-service  # ❌ Ignored
```

### After Standardization

**All services will support:**
```bash
# Override memory
podman run -e JAVA_OPTS="-Xmx512m -Xms256m" user-service

# Enable debugging
podman run -e JAVA_OPTS="-agentlib:jdwp=transport=dt_socket,server=y,suspend=n,address=*:5005" auth-service

# Add heap dump on OOM
podman run -e JAVA_OPTS="-XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/tmp" feed-service

# Custom GC logging
podman run -e JAVA_OPTS="-Xlog:gc*:file=/tmp/gc.log" media-service
```

## Recommended JVM Options for Containers

```bash
JAVA_OPTS="-XX:+UseContainerSupport \
           -XX:MaxRAMPercentage=75.0 \
           -XX:+UseG1GC \
           -XX:+ExitOnOutOfMemoryError \
           -Djava.security.egd=file:/dev/./urandom"
```

### Explanation:

| Option | Purpose |
|--------|---------|
| `-XX:+UseContainerSupport` | Respect container memory limits |
| `-XX:MaxRAMPercentage=75.0` | Use 75% of container memory for heap |
| `-XX:+UseG1GC` | Use G1 garbage collector (good for containers) |
| `-XX:+ExitOnOutOfMemoryError` | Exit on OOM (let orchestrator restart) |
| `-Djava.security.egd=...` | Fast entropy source (faster startup) |

## Changes Required

### Services Needing Updates (6):

1. **auth-service** - Remove script, add JAVA_OPTS
2. **feed-service** - Remove script, add JAVA_OPTS
3. **media-service** - Remove script, add JAVA_OPTS
4. **messaging-service** - Remove script, add JAVA_OPTS
5. **social-graph-service** - Change to shell form with JAVA_OPTS
6. **user-service** - Remove script, add JAVA_OPTS

### Services Needing Minor Updates (2):

7. **api-gateway** - Add default JAVA_OPTS values
8. **comment-service** - Fix path to /app/app.jar

## Impact of Standardization

### Before
- 3 different entrypoint patterns
- 6 services cannot accept JVM options
- Inconsistent behavior across services
- Difficult to tune memory/performance

### After
- 1 consistent pattern
- All services support JVM options
- Predictable behavior
- Easy to tune per environment

## Verification Plan

After standardization:

```bash
# Test 1: Service starts normally
podman run -d --name test-service user-service:latest
podman logs test-service

# Test 2: JVM options are applied
podman run -e JAVA_OPTS="-Xmx512m" user-service:latest
# Check logs for: -Xmx512m

# Test 3: Default options work
podman run user-service:latest
# Should use default JAVA_OPTS

# Test 4: Override works
podman run -e JAVA_OPTS="-Xmx1g -verbose:gc" user-service:latest
# Should see GC logs
```

## Summary

**Current State:**
- ❌ 3 inconsistent patterns
- ❌ 6 services lack JVM options support
- ❌ Unnecessary complexity (entrypoint scripts)

**Recommended State:**
- ✅ 1 consistent pattern across all services
- ✅ All services support JAVA_OPTS
- ✅ Container-aware defaults
- ✅ Runtime flexibility

---

**Next Action:** Standardize all services to use JAVA_OPTS pattern


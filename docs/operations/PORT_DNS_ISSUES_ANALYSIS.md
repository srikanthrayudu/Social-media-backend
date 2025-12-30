# PORT AND DNS ISSUES ANALYSIS - December 23, 2025

## 🚨 CRITICAL ISSUES FOUND

### PORT MAPPING MISMATCHES

| Service | Application Port | Docker Port Mapping | Status |
|---------|-----------------|---------------------|---------|
| **auth-service** | **8084** | **8080:8080** | ❌ **MISMATCH!** |
| user-service | 8081 | 8081:8081 | ✅ OK |
| media-service | 8082 | 8082:8082 | ✅ OK |
| feed-service | 8083 | 8083:8083 | ✅ OK |
| **comment-service** | **8085** | **8084:8084** | ❌ **MISMATCH!** |
| **social-graph-service** | **8086** | **8085:8085** | ❌ **MISMATCH!** |
| **messaging-service** | **8087** | **8086:8086** | ❌ **MISMATCH!** |
| api-gateway | 8080 | 8000:8000 | ⚠️ INTENTIONAL (external) |
| ml-model-v1 | 5000 | 5000:5000 | ✅ OK |

---

## DETAILED ISSUE BREAKDOWN

### 1. Auth Service Port Mismatch ❌

**Application Configuration:**
- `application.properties`: `server.port=8084`
- `application-container.properties`: `server.port=8084`

**Docker Compose Configuration:**
```yaml
auth-service:
  ports:
    - "8080:8080"  # ❌ WRONG! Should be "8084:8084"
```

**Impact:**
- Auth service starts on port 8084 inside the container
- Host tries to map 8080:8080, but container doesn't listen on 8080
- Service is unreachable from outside or the mapping doesn't work properly

**Fix Required:**
```yaml
auth-service:
  ports:
    - "8084:8084"  # ✅ CORRECT
```

---

### 2. Comment Service Port Mismatch ❌

**Application Configuration:**
- `application.properties`: `server.port=8085`

**Docker Compose Configuration:**
```yaml
comment-service:
  ports:
    - "8084:8084"  # ❌ WRONG! Should be "8085:8085"
```

**Impact:**
- Comment service starts on port 8085 inside container
- Host tries to map to 8084, which conflicts with auth-service's intended port
- Port conflict and unreachable service

**Fix Required:**
```yaml
comment-service:
  ports:
    - "8085:8085"  # ✅ CORRECT
```

---

### 3. Social Graph Service Port Mismatch ❌

**Application Configuration:**
- `application.yml`: `server.port: 8086`

**Docker Compose Configuration:**
```yaml
social-graph-service:
  ports:
    - "8085:8085"  # ❌ WRONG! Should be "8086:8086"
```

**Impact:**
- Social graph service starts on port 8086 inside container
- Host tries to map to 8085, which conflicts with comment-service's intended port
- Port conflict and unreachable service

**Fix Required:**
```yaml
social-graph-service:
  ports:
    - "8086:8086"  # ✅ CORRECT
```

---

### 4. Messaging Service Port Mismatch ❌

**Application Configuration:**
- `application.properties`: `server.port=8087`

**Docker Compose Configuration:**
```yaml
messaging-service:
  ports:
    - "8086:8086"  # ❌ WRONG! Should be "8087:8087"
```

**Impact:**
- Messaging service starts on port 8087 inside container
- Host tries to map to 8086, which conflicts with social-graph-service's intended port
- Port conflict and unreachable service

**Fix Required:**
```yaml
messaging-service:
  ports:
    - "8087:8087"  # ✅ CORRECT
```

---

### 5. API Gateway Service URL Mismatches ⚠️

**API Gateway Environment Variables (podman-compose2.yml):**
```yaml
api-gateway:
  environment:
    AUTH_SERVICE_URL: http://auth-service:8080        # ❌ Should be :8084
    COMMENT_SERVICE_URL: http://comment-service:8084  # ❌ Should be :8085
    SOCIAL_GRAPH_SERVICE_URL: http://social-graph-service:8085  # ❌ Should be :8086
    MESSAGING_SERVICE_URL: http://messaging-service:8086        # ❌ Should be :8087
```

**Impact:**
- API Gateway cannot reach backend services because it's using wrong ports
- All proxied requests to these services will fail
- 502 Bad Gateway or connection timeout errors

**Fix Required:**
```yaml
api-gateway:
  environment:
    AUTH_SERVICE_URL: http://auth-service:8084        # ✅ CORRECT
    COMMENT_SERVICE_URL: http://comment-service:8085  # ✅ CORRECT
    SOCIAL_GRAPH_SERVICE_URL: http://social-graph-service:8086  # ✅ CORRECT
    MESSAGING_SERVICE_URL: http://messaging-service:8087        # ✅ CORRECT
```

---

### 6. User Service Configuration Issue ⚠️

**User Service Environment (podman-compose2.yml):**
```yaml
user-service:
  environment:
    AUTH_SERVICE_URL: http://auth-service:8080  # ❌ Should be :8084
```

**Impact:**
- User service cannot communicate with auth service
- Token validation and authentication checks will fail

**Fix Required:**
```yaml
user-service:
  environment:
    AUTH_SERVICE_URL: http://auth-service:8084  # ✅ CORRECT
```

---

## DNS ISSUES ✅ (Already Fixed)

The Kubernetes DNS issues were already addressed in the previous fix:

✅ Auth Service webhook targets: Using Podman DNS names
✅ Feed Service URLs: Using Podman DNS names with env var support
✅ All services using correct container names (not .svc.cluster.local)

---

## SUMMARY OF REQUIRED FIXES

### podman-compose2.yml Changes:

1. **Line ~180** - Auth service ports:
   ```yaml
   ports:
     - "8084:8084"  # Changed from "8080:8080"
   ```

2. **Line ~320** - Comment service ports:
   ```yaml
   ports:
     - "8085:8085"  # Changed from "8084:8084"
   ```

3. **Line ~354** - Social graph service ports:
   ```yaml
   ports:
     - "8086:8086"  # Changed from "8085:8085"
   ```

4. **Line ~386** - Messaging service ports:
   ```yaml
   ports:
     - "8087:8087"  # Changed from "8086:8086"
   ```

5. **Line ~442** - API Gateway environment variables:
   ```yaml
   AUTH_SERVICE_URL: http://auth-service:8084
   COMMENT_SERVICE_URL: http://comment-service:8085
   SOCIAL_GRAPH_SERVICE_URL: http://social-graph-service:8086
   MESSAGING_SERVICE_URL: http://messaging-service:8087
   ```

6. **Line ~203** - User service environment:
   ```yaml
   AUTH_SERVICE_URL: http://auth-service:8084
   ```

---

## IMPACT ASSESSMENT

### Before Fix:
- ❌ Auth service unreachable on expected port
- ❌ Comment service cannot be accessed
- ❌ Social graph service cannot be accessed  
- ❌ Messaging service cannot be accessed
- ❌ API Gateway cannot reach 4 backend services
- ❌ User service cannot validate tokens with auth service
- ❌ Multiple port conflicts
- ❌ Cascade failures across the system

### After Fix:
- ✅ All services accessible on correct ports
- ✅ No port conflicts
- ✅ API Gateway can route to all services
- ✅ Inter-service communication works properly
- ✅ Authentication and authorization flow works
- ✅ Full system functionality restored

---

## ROOT CAUSE ANALYSIS

**Why did this happen?**

The port mappings in podman-compose2.yml appear to have been configured incorrectly, possibly due to:

1. Copy-paste errors when creating the compose file
2. Services being assigned sequential ports (8080, 8081, 8082...) without checking application configuration
3. Not verifying that compose port mappings match application.properties
4. Auth service intended to be on 8080 but application was configured for 8084

**Pattern detected:**
- Auth service: Expected 8080, actually 8084 (off by 4)
- Comment service: Mapped to 8084, actually 8085 (off by 1)
- Social graph: Mapped to 8085, actually 8086 (off by 1)
- Messaging: Mapped to 8086, actually 8087 (off by 1)

This suggests the compose file was built with incorrect base assumptions about service ports.

---

## AUTOMATED FIX SCRIPT

A script will be created to automatically fix all port issues in podman-compose2.yml.

---

## VERIFICATION CHECKLIST

After applying fixes:

- [ ] All containers start successfully
- [ ] `curl http://localhost:8084/actuator/health` returns 200 (auth-service)
- [ ] `curl http://localhost:8085/actuator/health` returns 200 (comment-service)
- [ ] `curl http://localhost:8086/actuator/health` returns 200 (social-graph-service)
- [ ] `curl http://localhost:8087/actuator/health` returns 200 (messaging-service)
- [ ] API Gateway can route to all services
- [ ] No port conflict errors in logs
- [ ] Inter-service communication works

---

**Status:** Issues identified, fixes ready to apply
**Priority:** CRITICAL - System cannot function properly with these mismatches
**Next Step:** Apply automated fixes to podman-compose2.yml


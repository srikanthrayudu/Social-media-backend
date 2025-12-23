# Podman Compose Dependency Flow - FIXED

**Date**: December 23, 2025  
**Status**: ✅ CORRECTED

## Problem Identified

The original `podman-compose2.yml` had several dependency flow issues:

1. ❌ **Circular Dependency**: auth-service depended on user-service (via depends_on)
2. ❌ **Missing Dependency**: feed-service was missing ml-model dependency
3. ⚠️ **Potential Issue**: Services could start before their required infrastructure

## Correct Startup Order (Fixed)

### Stage 1: Infrastructure Services (No dependencies)
These start first and MUST be healthy before any application services start:

1. **postgres-auth** (port 5432)
2. **postgres-user** (port 5433)
3. **postgres-media** (port 5434)
4. **redis** (port 6379)
5. **minio** (port 9000, 9001) ← Required by media-service
6. **mongodb** (port 27017) ← Required by comment, social-graph, messaging
7. **rabbitmq** (port 5672, 15672)

**Health Check**: All must report `healthy` status

---

### Stage 2: ML Model Service (Standalone)
8. **ml-model** (port 5000)
   - No dependencies on other services
   - Required by feed-service
   - Uses Python/Flask

---

### Stage 3: Core Services (Foundation Layer)

#### 3a. Auth Service (First Core Service)
9. **auth-service** (port 8084)
   - ✅ Depends on: postgres-auth, redis, rabbitmq
   - ❌ Does NOT depend on user-service (removed circular dependency)
   - Provides JWT tokens for all other services

#### 3b. User Service (Second Core Service)
10. **user-service** (port 8081)
    - ✅ Depends on: postgres-user, redis, rabbitmq, auth-service
    - Required by almost all other services
    - Manages user data and profiles

---

### Stage 4: Secondary Services (Depend on Core)

11. **media-service** (port 8082)
    - ✅ Depends on: postgres-media, redis, rabbitmq, **minio**, user-service
    - **CRITICAL**: minio MUST be healthy before media-service starts
    - Handles file uploads (images, videos)

12. **comment-service** (port 8085)
    - ✅ Depends on: mongodb, redis, rabbitmq, user-service
    - Manages post comments

13. **social-graph-service** (port 8086)
    - ✅ Depends on: mongodb, redis, rabbitmq, user-service
    - Manages follows, followers, relationships

14. **messaging-service** (port 8087)
    - ✅ Depends on: mongodb, redis, rabbitmq, user-service
    - Handles direct messages

---

### Stage 5: Feed Service (Depends on Multiple Services)

15. **feed-service** (port 8083)
    - ✅ Depends on: redis, rabbitmq, user-service, **media-service**, **ml-model**
    - **CRITICAL**: ml-model must be running for recommendation engine
    - Aggregates posts and generates personalized feeds

---

### Stage 6: API Gateway (Last to Start)

16. **api-gateway** (port 8080)
    - ✅ Depends on: ALL backend services + ml-model
    - Entry point for all client requests
    - Routes to appropriate microservices

---

## Dependency Graph (Visual)

```
INFRASTRUCTURE LAYER
├── postgres-auth ──────────┬─→ auth-service ──────┐
├── postgres-user ──────────┼─→ user-service ───────┼─→ media-service ─┐
├── postgres-media ─────────┤                       │                   │
├── redis ──────────────────┤                       │                   │
├── mongodb ────────────────┼─→ comment-service ────┤                   │
│                           ├─→ social-graph-svc ───┤                   │
│                           └─→ messaging-service ──┤                   │
├── rabbitmq ───────────────┤                       │                   │
└── minio ──────────────────┴───────────────────────┘                   │
                                                                         │
ML/AI LAYER                                                              │
└── ml-model ─────────────────────────────────────┬──────────────────────┤
                                                  │                      │
AGGREGATION LAYER                                 │                      │
└── feed-service ←────────────────────────────────┴──────────────────────┘
                                                  │
GATEWAY LAYER                                     │
└── api-gateway ←─────────────────────────────────┴─────────────────────┘
```

## Key Changes Made

### 1. Removed Circular Dependency
**BEFORE** (❌ WRONG):
```yaml
auth-service:
  depends_on:
    postgres-auth:
      condition: service_healthy
    redis:
      condition: service_healthy
    rabbitmq:
      condition: service_healthy
    user-service:           # ← CIRCULAR DEPENDENCY!
      condition: service_started
```

**AFTER** (✅ FIXED):
```yaml
auth-service:
  depends_on:
    postgres-auth:
      condition: service_healthy
    redis:
      condition: service_healthy
    rabbitmq:
      condition: service_healthy
  # No user-service dependency - auth is truly independent
```

### 2. Added ML Model Dependency to Feed Service
**BEFORE** (❌ MISSING):
```yaml
feed-service:
  depends_on:
    redis:
      condition: service_healthy
    rabbitmq:
      condition: service_healthy
    user-service:
      condition: service_started
    media-service:
      condition: service_started
  # Missing ml-model!
```

**AFTER** (✅ FIXED):
```yaml
feed-service:
  depends_on:
    redis:
      condition: service_healthy
    rabbitmq:
      condition: service_healthy
    user-service:
      condition: service_started
    media-service:
      condition: service_started
    ml-model:
      condition: service_started  # ← ADDED!
```

### 3. Confirmed MinIO Before Media Service
**✅ ALREADY CORRECT**:
```yaml
media-service:
  depends_on:
    postgres-media:
      condition: service_healthy
    redis:
      condition: service_healthy
    rabbitmq:
      condition: service_healthy
    minio:
      condition: service_healthy  # ← MinIO MUST be healthy first
    user-service:
      condition: service_started
```

## Startup Sequence Summary

| Order | Service | Waits For | Reason |
|-------|---------|-----------|--------|
| 1 | Infrastructure | Nothing | Foundation layer |
| 2 | ml-model | Nothing | Independent ML service |
| 3 | auth-service | Infrastructure only | JWT provider (no circular deps) |
| 4 | user-service | Infrastructure + auth | User data provider |
| 5 | media-service | Infrastructure + **minio** + user | S3 storage required |
| 5 | comment-service | Infrastructure + user | Can start in parallel |
| 5 | social-graph-service | Infrastructure + user | Can start in parallel |
| 5 | messaging-service | Infrastructure + user | Can start in parallel |
| 6 | feed-service | user + media + **ml-model** | Needs multiple services |
| 7 | api-gateway | ALL services | Entry point |

## Health Check Strategy

All services use appropriate health checks:

- **Infrastructure**: Native health checks (pg_isready, redis-cli ping, etc.)
- **Backend Services**: Spring Boot Actuator (`/actuator/health`)
- **ML Model**: Custom Flask endpoint (`/health`)
- **All use curl**: Standardized on curl (no wget)

## Benefits of This Flow

1. ✅ **No Circular Dependencies**: Services start in proper order
2. ✅ **Infrastructure First**: Databases/cache ready before apps
3. ✅ **S3 Before Media**: MinIO healthy before media-service needs it
4. ✅ **ML Model Available**: Ready before feed-service starts
5. ✅ **Parallel Startup**: Independent services can start simultaneously
6. ✅ **Gateway Last**: Only starts when all services are ready

## Troubleshooting

If services fail to start:

1. **Check infrastructure health**:
   ```bash
   podman ps -a | grep -E "(postgres|redis|minio|mongodb|rabbitmq)"
   ```

2. **Verify health status**:
   ```bash
   podman inspect <service-name> --format='{{.State.Health.Status}}'
   ```

3. **Check logs for dependency errors**:
   ```bash
   podman logs <service-name> | grep -i "connection\|error\|failed"
   ```

4. **Restart in stages** (use the staged startup script):
   ```bash
   ./start-compose2-staged.sh
   ```

## Related Files

- `podman-compose2.yml` - Main compose file (now fixed)
- `start-compose2-staged.sh` - Staged startup script
- `quick-start.sh` - Simple all-at-once startup
- `CURL_STANDARDIZATION_COMPLETE.md` - Health check standardization

---

**Last Updated**: December 23, 2025  
**Status**: Ready for deployment with correct dependency flow


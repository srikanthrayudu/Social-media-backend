# Service Startup Flow - run-local-complete.sh

This document shows the exact service startup flow that matches the docker-compose.yml dependencies.

## Flow Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                    INFRASTRUCTURE LAYER                         │
├─────────────────────────────────────────────────────────────────┤
│  PostgreSQL (5432) → authdb, userdb, mediadb                   │
│  MongoDB (27017)   → commentdb, socialgraphdb, messagingdb     │
│  Redis (6379)      → Cache                                      │
│  RabbitMQ (5672)   → Message Queue                             │
│  MinIO (9000)      → Object Storage (optional)                 │
└─────────────────────────────────────────────────────────────────┘
                              ↓
                    Wait for health checks
                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                   APPLICATION LAYER                             │
└─────────────────────────────────────────────────────────────────┘

Step 1: Auth Service (8084)
  ├─ Depends: PostgreSQL, Redis, RabbitMQ
  ├─ Wait for /actuator/health
  └─ Status: ✓ Ready

Step 2: User Service (8081)
  ├─ Depends: PostgreSQL, Redis, RabbitMQ, Auth Service
  ├─ Wait for /actuator/health
  └─ Status: ✓ Ready

Step 3: ML Model (5000)
  ├─ Depends: None (infrastructure only)
  ├─ Wait for /health
  └─ Status: ✓ Ready

Step 4: Media Service (8082)
  ├─ Depends: PostgreSQL, Redis, RabbitMQ, MinIO, User Service
  ├─ Wait for /actuator/health
  └─ Status: ✓ Ready

Step 5: Feed Service (8083)
  ├─ Depends: Redis, RabbitMQ, User, Media, ML Model
  ├─ Wait for /actuator/health
  └─ Status: ✓ Ready

Step 6: Comment Service (8085)
  ├─ Depends: MongoDB, Redis, RabbitMQ, User Service
  ├─ Wait for /actuator/health
  └─ Status: ✓ Ready

Step 7: Social Graph Service (8086)
  ├─ Depends: MongoDB, Redis, RabbitMQ, User Service
  ├─ Wait for /actuator/health
  └─ Status: ✓ Ready

Step 8: Messaging Service (8087)
  ├─ Depends: MongoDB, Redis, RabbitMQ, User Service
  ├─ Wait for /actuator/health
  └─ Status: ✓ Ready

Step 9: API Gateway (8080)
  ├─ Depends: ALL services above
  ├─ Wait for /actuator/health
  └─ Status: ✓ Ready

                              ↓
┌─────────────────────────────────────────────────────────────────┐
│                   ALL SERVICES RUNNING                          │
└─────────────────────────────────────────────────────────────────┘
```

## Dependency Graph

```
Infrastructure (PostgreSQL, MongoDB, Redis, RabbitMQ, MinIO)
    ↓
    ├──→ auth-service (8084)
    │       ↓
    │       └──→ user-service (8081)
    │               ↓
    │               ├──→ media-service (8082)
    │               │       ↓
    │               ├──→ comment-service (8085)
    │               │       ↓
    │               ├──→ social-graph-service (8086)
    │               │       ↓
    │               ├──→ messaging-service (8087)
    │               │       ↓
    │               └───────┴──→ feed-service (8083) ←─── ml-model (5000)
    │                               ↓
    └───────────────────────────────┴──→ api-gateway (8080)
```

## Key Differences from Previous Version

### ❌ BEFORE (Incorrect Order)
```
1. auth-service
2. user-service
3. media-service      ← WRONG: Started too early
4. ml-model           ← WRONG: Started too late (no dependencies)
5. feed-service       ← WRONG: Started before ml-model was ready
6. comment-service
7. social-graph-service
8. messaging-service
9. api-gateway
```

### ✅ AFTER (Correct Order)
```
1. auth-service
2. user-service
3. ml-model           ← FIXED: Starts early (no service deps)
4. media-service      ← FIXED: Starts after user-service
5. feed-service       ← FIXED: Starts RIGHT AFTER media + ml-model ready
6. comment-service
7. social-graph-service
8. messaging-service
9. api-gateway
```

## Health Check Strategy

Each service now waits for proper health verification before starting the next:

1. **Start service process** (mvn spring-boot:run or python3 main.py)
2. **Wait up to 120 seconds** for health endpoint to respond
3. **Check every 2 seconds**:
   - Java services: `http://localhost:{port}/actuator/health`
   - ML model: `http://localhost:5000/health`
4. **Report progress** every 10 seconds
5. **Only proceed** when service is healthy (HTTP 200 OK)

## Matching Docker Compose

The script now exactly matches the `depends_on` declarations in docker-compose.yml:

| Service | Docker Compose Dependencies | Script Behavior |
|---------|----------------------------|-----------------|
| auth-service | postgres, redis, rabbitmq | ✓ Starts first after infra |
| user-service | postgres, redis, rabbitmq, auth-service | ✓ Waits for auth health |
| ml-model | (none) | ✓ Starts early, no wait |
| media-service | postgres, redis, rabbitmq, minio, user-service | ✓ Waits for user health |
| comment-service | mongodb, redis, rabbitmq, user-service | ✓ Waits for user health |
| social-graph-service | mongodb, redis, rabbitmq, user-service | ✓ Waits for user health |
| messaging-service | mongodb, redis, rabbitmq, user-service | ✓ Waits for user health |
| feed-service | redis, rabbitmq, user, media, ml-model | ✓ Waits for all deps |
| api-gateway | ALL services | ✓ Starts last |

## Startup Time Estimate

- **Infrastructure**: ~10-15 seconds (already running via systemd)
- **auth-service**: ~30-45 seconds (first service, DB migration)
- **user-service**: ~30-45 seconds (DB migration)
- **ml-model**: ~10-20 seconds (Python, no DB)
- **media-service**: ~30-40 seconds
- **comment/social-graph/messaging**: ~25-35 seconds each (parallel potential)
- **feed-service**: ~30-40 seconds
- **api-gateway**: ~25-35 seconds

**Total estimated time**: ~3-5 minutes for complete startup

## Parallel Opportunities

Services that could start in parallel (same dependency level):
- comment-service, social-graph-service, messaging-service (all depend only on user-service)

Current script runs them sequentially for simplicity and logging clarity, but could be enhanced to run these three in parallel.

## Verification

After all services start, verify the complete stack:

```bash
# Check all services are healthy
./run-local-complete.sh status

# Test the complete flow through API Gateway
curl http://localhost:8080/actuator/health

# Test individual services
curl http://localhost:8084/actuator/health  # Auth
curl http://localhost:8081/actuator/health  # User
curl http://localhost:5000/health           # ML Model
curl http://localhost:8082/actuator/health  # Media
curl http://localhost:8083/actuator/health  # Feed
curl http://localhost:8085/actuator/health  # Comment
curl http://localhost:8086/actuator/health  # Social Graph
curl http://localhost:8087/actuator/health  # Messaging
```

## Troubleshooting

If a service fails to become healthy:

1. **Check the logs**: `tail -f logs/local/{service-name}.log`
2. **Verify dependencies**: Ensure previous services are healthy
3. **Check ports**: `lsof -i :{port}`
4. **Manual start**: `cd {service} && mvn spring-boot:run`
5. **Restart**: `./run-local-complete.sh restart`


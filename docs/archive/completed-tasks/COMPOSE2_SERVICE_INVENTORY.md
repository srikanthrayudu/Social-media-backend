# 🚀 Complete Service Inventory - Podman Compose 2

## All Services That Will Run

When you execute `./build-and-start-compose2.sh`, a total of **15 services** will start:

---

## 📊 Service Breakdown

### 1️⃣ Infrastructure Services (6 services)

| Service | Container | Port | Purpose |
|---------|-----------|------|---------|
| **postgres-auth** | postgres:16-alpine | 5432 | Auth service database |
| **postgres-user** | postgres:16-alpine | 5433→5432 | User service database |
| **postgres-media** | postgres:16-alpine | 5434→5432 | Media service database |
| **redis** | redis:7-alpine | 6379 | Caching layer |
| **mongodb** | mongo:7-jammy | 27017 | NoSQL database (comments, social graph, messaging) |
| **rabbitmq** | rabbitmq:3-management-alpine | 5672, 15672 | Message queue |
| **minio** | minio/minio:latest | 9000, 9001 | S3-compatible object storage |

**Total:** 7 infrastructure containers

---

### 2️⃣ Java Microservices (8 services)

| Service | Build Type | Port | Technology | Dependencies |
|---------|-----------|------|------------|--------------|
| **auth-service** | JAR | 8080 | Spring Boot | postgres-auth, redis, rabbitmq |
| **user-service** | JAR | 8081 | Spring Boot | postgres-user, redis, rabbitmq |
| **media-service** | JAR | 8082 | Spring Boot | postgres-media, redis, rabbitmq, minio |
| **feed-service** | JAR | 8083 | Spring Boot | redis, rabbitmq, ml-model |
| **comment-service** | JAR | 8084 | Spring Boot | mongodb, redis, rabbitmq |
| **social-graph-service** | JAR | 8085 | Spring Boot | mongodb, redis, rabbitmq |
| **messaging-service** | JAR | 8086 | Spring Boot | mongodb, redis, rabbitmq |
| **api-gateway** | JAR | 8000 | Spring Boot | All services |

**Total:** 8 Java containers

---

### 3️⃣ Python Microservice (1 service)

| Service | Build Type | Port | Technology | Dependencies |
|---------|-----------|------|------------|--------------|
| **ml-model** | Python | 5000 | FastAPI + PyTorch | None (standalone) |

**Total:** 1 Python container

---

## 🎯 Grand Total

```
Infrastructure:  7 containers
Java Services:   8 containers
Python Service:  1 container
─────────────────────────────
TOTAL:          16 containers
```

---

## 🔧 Build Process

### What Gets Built in STEP 1 (Pre-build):

✅ **Java Services Only** (Maven builds JARs):
```bash
auth-service      → target/auth-service-1.0.jar
user-service      → target/user-service-1.0.jar
media-service     → target/media-service-1.0.jar
feed-service      → target/feed-service-1.0.jar
comment-service   → target/comment-service-1.0.jar
social-graph-service → target/social-graph-service-1.0.jar
messaging-service → target/messaging-service-1.0.jar
api-gateway       → target/api-gateway-1.0.jar
```

❌ **NOT Built in STEP 1:**
- Infrastructure services (pulled as images)
- ml-model (builds during compose up)

### What Gets Built in STEP 3 (During compose up):

✅ **All Service Containers:**
```bash
# Infrastructure (pulled from registries)
postgres-auth, postgres-user, postgres-media
redis, mongodb, rabbitmq, minio

# Java services (built from Containerfile2 + JARs)
auth-service, user-service, media-service
feed-service, comment-service, social-graph-service
messaging-service, api-gateway

# Python service (built from Containerfile + source)
ml-model ← Built here!
```

---

## 🌐 Access URLs

### Application Services

```
API Gateway:        http://localhost:8000  ← Main entry point
Auth Service:       http://localhost:8080
User Service:       http://localhost:8081
Media Service:      http://localhost:8082
Feed Service:       http://localhost:8083
Comment Service:    http://localhost:8084
Social Graph:       http://localhost:8085
Messaging Service:  http://localhost:8086
ML Model:           http://localhost:5000  ← Python FastAPI
```

### Management UIs

```
MinIO Console:      http://localhost:9001
  User: minioadmin
  Pass: minioadmin

RabbitMQ Console:   http://localhost:15672
  User: guest
  Pass: guest
```

### Database Connections

```
PostgreSQL (Auth):     localhost:5432
PostgreSQL (User):     localhost:5433
PostgreSQL (Media):    localhost:5434
Redis:                 localhost:6379
MongoDB:               localhost:27017
RabbitMQ:              localhost:5672
MinIO S3 API:          localhost:9000
```

---

## 🔍 Service Dependencies

### Dependency Tree:

```
Infrastructure Services (No dependencies)
├── postgres-auth
├── postgres-user
├── postgres-media
├── redis
├── mongodb
├── rabbitmq
└── minio
    ↓
Core Services
├── auth-service (depends on: postgres-auth, redis, rabbitmq)
├── user-service (depends on: postgres-user, redis, rabbitmq, auth-service)
└── ml-model (no dependencies) ← Python service
    ↓
Data Services
├── media-service (depends on: postgres-media, redis, rabbitmq, minio, user-service)
├── feed-service (depends on: redis, rabbitmq, user-service, media-service, ml-model)
├── comment-service (depends on: mongodb, redis, rabbitmq, user-service)
├── social-graph-service (depends on: mongodb, redis, rabbitmq, user-service)
└── messaging-service (depends on: mongodb, redis, rabbitmq, user-service)
    ↓
API Gateway
└── api-gateway (depends on: all services)
```

### ML-Model's Role:

```
ml-model (Python FastAPI)
    ↓ provides ranking API
feed-service (Java Spring Boot)
    ↓ provides feed API
api-gateway
    ↓ exposes to clients
Users
```

---

## 📋 Health Checks

### Services with Health Checks:

```
✅ postgres-auth      → pg_isready
✅ postgres-user      → pg_isready
✅ postgres-media     → pg_isready
✅ redis              → redis-cli ping
✅ mongodb            → mongosh ping
✅ rabbitmq           → rabbitmq-diagnostics ping
✅ minio              → curl /minio/health/live
✅ ml-model           → curl /health (FastAPI endpoint)
```

### Services without Health Checks:

```
⚠️ Java services (depend on infrastructure health)
```

---

## 💾 Storage Volumes

All data persists in Docker volumes:

```
postgres-auth-data     → Auth database
postgres-user-data     → User database
postgres-media-data    → Media database
redis-data             → Cache data
mongodb-data           → NoSQL data (comments, social graph, messages)
rabbitmq-data          → Message queue data
minio-data             → Object storage (media files)
```

---

## 🚦 Startup Order

**Phase 1:** Infrastructure (parallel)
```
postgres-auth, postgres-user, postgres-media,
redis, mongodb, rabbitmq, minio
```

**Phase 2:** Core Services (waits for infrastructure)
```
auth-service → user-service
ml-model (parallel, no dependencies)
```

**Phase 3:** Data Services (waits for core)
```
media-service, feed-service,
comment-service, social-graph-service,
messaging-service
```

**Phase 4:** Gateway (waits for all)
```
api-gateway
```

---

## 🎯 ML-Model Specifics

### Build Process:

```dockerfile
FROM python:3.11-slim
WORKDIR /app
COPY requirements.txt .
RUN pip install --extra-index-url https://download.pytorch.org/whl/cpu -r requirements.txt
COPY . .
CMD ["python", "main.py"]
```

### Runtime:

- **Language:** Python 3.11
- **Framework:** FastAPI
- **ML Library:** PyTorch (CPU-only)
- **Entry Point:** `python main.py`
- **Port:** 5000
- **Health Check:** GET /health
- **Main Endpoint:** POST /rank

### Used By:

- feed-service → ML_MODEL_URL=http://ml-model:5000

---

## 📊 Resource Summary

### Container Count by Type:

```
Databases:      4 (3× PostgreSQL + 1× MongoDB)
Cache:          1 (Redis)
Messaging:      1 (RabbitMQ)
Storage:        1 (MinIO)
Java Services:  8 (Spring Boot)
Python Service: 1 (FastAPI) ← ml-model
─────────────────────────────
TOTAL:         16 containers
```

### Port Usage:

```
5000          → ml-model (Python)
5432-5434     → PostgreSQL instances
5672          → RabbitMQ AMQP
6379          → Redis
8000          → api-gateway
8080-8086     → Java microservices
9000-9001     → MinIO (API + Console)
15672         → RabbitMQ Management UI
27017         → MongoDB
```

---

## ✅ Yes, ML-Model Will Run!

**Summary:**
- ✅ ML-Model is included in podman-compose2.yml
- ✅ Builds automatically during `podman compose up`
- ✅ Starts as a container alongside Java services
- ✅ Accessible at http://localhost:5000
- ✅ Used by feed-service for ranking reels
- ✅ No pre-building needed (it's Python, not Java)

**You don't need to do anything special - just run the script! 🚀**

```bash
./build-and-start-compose2.sh
```

And ml-model will be up and running with everything else!


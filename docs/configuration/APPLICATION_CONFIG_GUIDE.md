# Application Configuration Guide

## 📋 Configuration Structure

Each microservice has **exactly 2 configuration files**:

| File | Purpose | Environment |
|------|---------|-------------|
| `application.properties` | Local/Native deployment | Uses `localhost` |
| `application.yml` | Docker/Podman deployment | Uses service names |

---

## 🎯 Service Configuration Overview

### 1. Auth Service (Port 8084)
**PostgreSQL Database**
- **Local:** `jdbc:postgresql://localhost:5432/authdb`
- **Docker:** `jdbc:postgresql://postgres-auth:5432/authdb`

### 2. User Service (Port 8081)
**PostgreSQL + Redis**
- **Local:** `localhost:5432/userdb`, `localhost:6379`
- **Docker:** `postgres-user:5432/userdb`, `redis:6379`

### 3. Media Service (Port 8082)
**PostgreSQL + Redis + RabbitMQ + MinIO**
- **Local:** 
  - PostgreSQL: `localhost:5432/mediadb`
  - Redis: `localhost:6379`
  - RabbitMQ: `localhost:5672`
  - MinIO: `localhost:9000`
  - Buckets: `reels`, `posts`
- **Docker:**
  - PostgreSQL: `postgres-media:5432/mediadb`
  - Redis: `redis:6379`
  - RabbitMQ: `rabbitmq:5672`
  - MinIO: `minio:9000`

### 4. Feed Service (Port 8083)
**Stateless aggregator**
- **Local:** `localhost:8081` (user), `localhost:8082` (media)
- **Docker:** `user-service:8081`, `media-service:8082`

### 5. Comment Service (Port 8085)
**MongoDB**
- **Local:** `mongodb://admin:admin123@localhost:27017/commentdb?authSource=admin`
- **Docker:** `mongodb://admin:admin123@mongodb:27017/commentdb?authSource=admin`

### 6. Messaging Service (Port 8087)
**MongoDB + Redis**
- **Local:** `localhost:27017/messaging`, `localhost:6379`
- **Docker:** `mongodb:27017/messaging`, `redis:6379`

### 7. Social Graph Service (Port 8086)
**MongoDB**
- **Local:** `mongodb://admin:admin123@localhost:27017/socialgraphdb?authSource=admin`
- **Docker:** `mongodb://admin:admin123@mongodb:27017/socialgraphdb?authSource=admin`

### 8. API Gateway (Port 8080)
**Redis + Routes to all services**
- **Local:** All service URLs use `localhost:PORT`
- **Docker:** All service URLs use `service-name:PORT`

---

## 🚀 Running Services

### Local/Native Development

Spring Boot automatically uses `application.properties`:

```bash
# Single service
cd user-service
mvn spring-boot:run

# All services
./run-all-native.sh
```

**Prerequisites:**
- PostgreSQL running on port 5432
- MongoDB running on port 27017
- Redis running on port 6379
- MinIO running on port 9000
- RabbitMQ running on port 5672

### Docker/Podman Deployment

Spring Boot automatically uses `application.yml`:

```bash
# Docker Compose
docker-compose up --build

# Podman Compose
podman-compose up --build
```

**No prerequisites needed** - all infrastructure is containerized.

---

## 🔧 Environment Variables

Both configuration files support environment variable overrides:

```bash
# Example: Override database URL
export SPRING_DATASOURCE_URL=jdbc:postgresql://custom-host:5432/authdb

# Example: Override JWT secret
export AUTH_JWT_SECRET=YourCustomSecretKey

# Example: Override MinIO endpoint
export MEDIA_S3_ENDPOINT=http://custom-minio:9000
```

---

## 📝 Configuration Defaults

### Common Settings (All Services)

```properties
# JWT Secret (must be same across all services)
auth.jwt.secret=MySecureJwtKey2025-ChangeMeInProduction-64CharSecret12345

# Webhook Secrets
auth.webhook.secret=default-webhook-secret-change-me-in-production
user.sync.webhook.secret=default-webhook-secret-change-me
```

### Database Credentials

**PostgreSQL:**
- Username: `postgres`
- Password: `postgres`

**MongoDB:**
- Username: `admin`
- Password: `admin123`
- Auth Source: `admin`

**MinIO:**
- Access Key: `minioadmin`
- Secret Key: `minioadmin`
- Buckets: `reels`, `posts`

**RabbitMQ:**
- Username: `guest`
- Password: `guest`

**Redis:**
- No authentication (default)

---

## 🎨 File Naming Convention

✅ **DO:**
- `application.properties` - Local deployment
- `application.yml` - Docker deployment

❌ **DON'T:**
- `application-local.properties`
- `application-container.yml`
- `application-prod.properties`
- `application-native.properties`

**Reason:** Spring Boot automatically detects and uses the appropriate file based on format. No need for profiles!

---

## 🔍 Troubleshooting

### Issue: Service can't connect to database

**Local deployment:**
1. Check if infrastructure is running: `./verify-connections.sh`
2. Verify `application.properties` uses `localhost`

**Docker deployment:**
1. Check if containers are running: `docker ps`
2. Verify `application.yml` uses service names (e.g., `postgres-auth`)

### Issue: Wrong configuration being used

**Check which file is active:**
```bash
# Look for this in startup logs
# Spring Boot will show which configuration file(s) it's using
mvn spring-boot:run | grep "application"
```

---

## ✨ Benefits

1. **Simplicity** - Only 2 files per service
2. **No profiles** - Spring Boot auto-detects based on file type
3. **Clear purpose** - `.properties` = local, `.yml` = Docker
4. **Consistent** - All services follow same pattern
5. **Maintainable** - Less duplication, easier updates

---

## 📚 Related Documentation

- `CONFIG_CONSOLIDATION_COMPLETE.txt` - Full consolidation summary
- `APPLICATION_PROPERTIES_VERIFIED.md` - Detailed connection verification
- `MINIO_FINAL_SUMMARY.txt` - MinIO bucket configuration
- `SETUP_COMPLETE.txt` - Quick setup reference

---

**Last Updated:** December 24, 2025  
**Status:** ✅ All services configured and verified


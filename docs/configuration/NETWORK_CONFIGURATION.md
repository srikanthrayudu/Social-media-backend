# Network Configuration for Local Development

## 🔍 Issue Fixed

**Problem:** When running infrastructure in Docker containers and services locally on the host machine, there were network connectivity issues because:

1. Infrastructure containers were isolated on a custom bridge network (`social-backend-network`)
2. Local services (running on host) couldn't properly communicate with containerized infrastructure
3. The network didn't expose containers to the host in an accessible way

## ✅ Solution Applied

### 1. Network Configuration
```yaml
networks:
  social-backend-network:
    driver: bridge
    driver_opts:
      com.docker.network.bridge.host_binding_ipv4: "0.0.0.0"
```

This ensures the bridge network binds to all interfaces, making it accessible from the host.

### 2. Extra Hosts Added to All Services
```yaml
extra_hosts:
  - "host.docker.internal:host-gateway"
```

This allows containers to communicate back to the host machine if needed (e.g., if you run some services in containers and others on the host).

## 📡 How Local Services Should Connect

When running your Spring Boot services **locally** (outside Docker), use these connection strings:

### PostgreSQL Connections

**Auth Service:**
```properties
# application.properties or application.yml
spring.datasource.url=jdbc:postgresql://localhost:5432/authdb
spring.datasource.username=postgres
spring.datasource.password=postgres
```

**User Service:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5433/userdb
spring.datasource.username=postgres
spring.datasource.password=postgres
```

**Media Service:**
```properties
spring.datasource.url=jdbc:postgresql://localhost:5434/mediadb
spring.datasource.username=postgres
spring.datasource.password=postgres
```

### Redis Connection
```properties
spring.redis.host=localhost
spring.redis.port=6379
```

### MongoDB Connection
```properties
spring.data.mongodb.uri=mongodb://admin:admin123@localhost:27017
# Or individual properties:
spring.data.mongodb.host=localhost
spring.data.mongodb.port=27017
spring.data.mongodb.username=admin
spring.data.mongodb.password=admin123
spring.data.mongodb.authentication-database=admin
```

### RabbitMQ Connection
```properties
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
```

### MinIO (S3) Connection
```properties
minio.url=http://localhost:9000
minio.access-key=minioadmin
minio.secret-key=minioadmin
```

## 🐳 How Services in Containers Should Connect

If you run some services **inside Docker containers** (using the same network), they should use service names:

```properties
# PostgreSQL
spring.datasource.url=jdbc:postgresql://postgres-auth:5432/authdb

# Redis
spring.redis.host=redis

# MongoDB
spring.data.mongodb.host=mongodb

# RabbitMQ
spring.rabbitmq.host=rabbitmq

# MinIO
minio.url=http://minio:9000
```

## 🔀 Mixed Environment (Some in Docker, Some Local)

If you're running infrastructure in Docker but some services locally and some in Docker:

### Local Services → Infrastructure
Use `localhost:PORT` (as shown in "Local Services" section above)

### Containerized Services → Infrastructure
Use service names (as shown in "Services in Containers" section above)

### Local Services → Containerized Services
Use `localhost:SERVICE_PORT`:
```
# Example: Local service calling containerized auth-service
auth-service.url=http://localhost:8084
```

### Containerized Services → Local Services
Use `host.docker.internal:SERVICE_PORT`:
```
# Example: Containerized service calling local auth-service
auth-service.url=http://host.docker.internal:8084
```

## 🧪 Testing Connectivity

### From Host Machine to Infrastructure

```bash
# Test PostgreSQL
psql -h localhost -p 5432 -U postgres -d authdb

# Test Redis
redis-cli -h localhost -p 6379 ping

# Test MongoDB
mongosh "mongodb://admin:admin123@localhost:27017"

# Test RabbitMQ
curl -u guest:guest http://localhost:15672/api/overview

# Test MinIO
curl http://localhost:9000/minio/health/live
```

### From Container to Host

```bash
# Enter any container
docker exec -it postgres-auth sh

# Try to reach host
ping host.docker.internal
```

## 🔧 Network Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                         Host Machine                         │
│                                                              │
│  ┌────────────────┐  ┌────────────────┐  ┌──────────────┐  │
│  │  Auth Service  │  │  User Service  │  │ Feed Service │  │
│  │  (local:8084)  │  │  (local:8081)  │  │ (local:8083) │  │
│  └────────┬───────┘  └────────┬───────┘  └──────┬───────┘  │
│           │                   │                  │           │
│           │  localhost:5432,  │  localhost:6379, │          │
│           │  localhost:27017  │  localhost:5672  │          │
│           │                   │                  │           │
│  ─────────┴───────────────────┴──────────────────┴─────────  │
│                                                              │
│  ┌──────────────────────────────────────────────────────┐  │
│  │        Docker Bridge Network (social-backend)         │  │
│  │                                                        │  │
│  │  ┌──────────┐  ┌───────┐  ┌─────────┐  ┌──────────┐ │  │
│  │  │PostgreSQL│  │ Redis │  │ MongoDB │  │ RabbitMQ │ │  │
│  │  │:5432/33/4│  │ :6379 │  │ :27017  │  │ :5672    │ │  │
│  │  └──────────┘  └───────┘  └─────────┘  └──────────┘ │  │
│  │                                                        │  │
│  │  Port mapping: 0.0.0.0:HOST_PORT → CONTAINER_PORT    │  │
│  └──────────────────────────────────────────────────────┘  │
│                                                              │
└──────────────────────────────────────────────────────────────┘
```

## 📋 Port Mapping Summary

| Infrastructure | Container Port | Host Port | Local Service Connects To |
|----------------|----------------|-----------|---------------------------|
| postgres-auth  | 5432 | 5432 | localhost:5432 |
| postgres-user  | 5432 | 5433 | localhost:5433 |
| postgres-media | 5432 | 5434 | localhost:5434 |
| redis          | 6379 | 6379 | localhost:6379 |
| mongodb        | 27017 | 27017 | localhost:27017 |
| rabbitmq (AMQP)| 5672 | 5672 | localhost:5672 |
| rabbitmq (Mgmt)| 15672 | 15672 | localhost:15672 |
| minio (API)    | 9000 | 9000 | localhost:9000 |
| minio (Console)| 9001 | 9001 | localhost:9001 |

## ⚙️ Profile-Based Configuration (Recommended)

Create different Spring profiles for different environments:

**application-local.yml** (for local development):
```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/authdb
  redis:
    host: localhost
  rabbitmq:
    host: localhost
```

**application-docker.yml** (for running in containers):
```yaml
spring:
  datasource:
    url: jdbc:postgresql://postgres-auth:5432/authdb
  redis:
    host: redis
  rabbitmq:
    host: rabbitmq
```

Then run with:
```bash
# Local development
mvn spring-boot:run -Dspring-boot.run.profiles=local

# In container
java -jar app.jar --spring.profiles.active=docker
```

## 🚀 Starting Infrastructure

```bash
# Start all infrastructure
./setup-local-infra.sh

# Or manually
docker compose -f docker-compose-infra.yml up -d

# Check status
docker compose -f docker-compose-infra.yml ps
```

## 🛠️ Troubleshooting

### Cannot connect to database from local service

1. **Check if infrastructure is running:**
   ```bash
   docker ps
   ```

2. **Check if ports are exposed:**
   ```bash
   netstat -tulpn | grep 5432
   netstat -tulpn | grep 6379
   ```

3. **Test connection:**
   ```bash
   telnet localhost 5432
   ```

4. **Check firewall:**
   ```bash
   sudo ufw status
   ```

### Container cannot reach host service

1. **Verify extra_hosts is configured:**
   ```bash
   docker inspect postgres-auth | grep -A 5 ExtraHosts
   ```

2. **Test from container:**
   ```bash
   docker exec -it postgres-auth ping host.docker.internal
   ```

### DNS resolution issues

If you see DNS errors, try:
1. Restart Docker daemon
2. Use IP addresses instead of hostnames temporarily
3. Check `/etc/resolv.conf` in containers

## 📚 Related Documentation

- [INFRASTRUCTURE_SETUP_GUIDE.md](INFRASTRUCTURE_SETUP_GUIDE.md) - Complete setup guide
- [LOCAL_DEVELOPMENT_GUIDE.md](LOCAL_DEVELOPMENT_GUIDE.md) - Local development workflows
- [INFRA_QUICK_REF.md](INFRA_QUICK_REF.md) - Quick reference card

---

**Last Updated:** December 24, 2025  
**Network Configuration Version:** 2.0 (Fixed for local development)


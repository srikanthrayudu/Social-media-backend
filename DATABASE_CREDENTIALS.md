# Database Connection Details

This document contains all database names, passwords, and connection details for the Social Media Backend application.

---

## 📊 PostgreSQL Databases

### 1. Auth Service Database
- **Container Name**: `postgres-auth`
- **Database Name**: `authdb`
- **Username**: `postgres`
- **Password**: `postgres`
- **Port (Host)**: `5432`
- **Port (Container)**: `5432`
- **JDBC URL (Docker)**: `jdbc:postgresql://postgres-auth:5432/authdb`
- **JDBC URL (Local)**: `jdbc:postgresql://localhost:5432/authdb`
- **Volume**: `postgres-auth-data`

### 2. Media Service Database
- **Container Name**: `postgres-media`
- **Database Name**: `mediadb`
- **Username**: `postgres`
- **Password**: `postgres`
- **Port (Host)**: `5433`
- **Port (Container)**: `5432`
- **JDBC URL (Docker)**: `jdbc:postgresql://postgres-media:5432/mediadb`
- **JDBC URL (Local)**: `jdbc:postgresql://localhost:5433/mediadb`
- **Volume**: `postgres-media-data`

### 3. User Service Database
- **Container Name**: `postgres-user`
- **Database Name**: `userdb`
- **Username**: `postgres`
- **Password**: `postgres`
- **Port (Host)**: `5434`
- **Port (Container)**: `5432`
- **JDBC URL (Docker)**: `jdbc:postgresql://postgres-user:5432/userdb`
- **JDBC URL (Local)**: `jdbc:postgresql://localhost:5434/userdb`
- **Volume**: `postgres-user-data`

---

## 🍃 MongoDB Database

### Messaging Service Database
- **Container Name**: `mongodb`
- **Database Name**: `messaging`
- **Port (Host)**: `27017`
- **Port (Container)**: `27017`
- **Connection URI (Docker)**: `mongodb://mongodb:27017/messaging`
- **Connection URI (Local)**: `mongodb://localhost:27017/messaging`
- **Volume**: `mongodb-data`
- **Authentication**: None (default setup)

---

## 🔴 Redis Cache

### Redis Cache & Session Store
- **Container Name**: `redis`
- **Port (Host)**: `6379`
- **Port (Container)**: `6379`
- **Host (Docker)**: `redis`
- **Host (Local)**: `localhost`
- **Password**: None (default setup)
- **Volume**: `redis-data`
- **Persistence**: AOF (Append Only File) enabled

---

## 📦 MinIO Object Storage (S3-compatible)

### MinIO Storage
- **Container Name**: `minio`
- **Access Key**: `minioadmin`
- **Secret Key**: `minioadmin`
- **API Port (Host)**: `9000`
- **Console Port (Host)**: `9001`
- **API Endpoint (Docker)**: `http://minio:9000`
- **API Endpoint (Local)**: `http://localhost:9000`
- **Console URL**: `http://localhost:9001`
- **Volume**: `minio-data`

---

## 🐰 RabbitMQ Message Queue

### RabbitMQ
- **Container Name**: `rabbitmq`
- **Username**: `guest`
- **Password**: `guest`
- **AMQP Port (Host)**: `5672`
- **Management UI Port (Host)**: `15672`
- **Host (Docker)**: `rabbitmq`
- **Host (Local)**: `localhost`
- **Management Console**: `http://localhost:15672`
- **Volume**: `rabbitmq-data`

---

## 🔐 Security & Secrets

### JWT Secret
- **Secret Key**: `a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ`
- **Used By**: All services for JWT token verification
- **Environment Variable**: `AUTH_JWT_SECRET`

### Webhook Secrets

#### Auth Webhook Secret
- **Secret**: `production-auth-webhook-secret-2025`
- **Purpose**: For auth-service to send authentication events to other services
- **Environment Variable**: `AUTH_WEBHOOK_SECRET`

#### User Sync Webhook Secret
- **Secret**: `production-user-sync-webhook-secret-2025`
- **Purpose**: For user-service to send user sync events to other services
- **Environment Variable**: `USER_SYNC_WEBHOOK_SECRET`

#### General Webhook Secret
- **Secret**: `production-webhook-secret-2025`
- **Purpose**: General webhook signature validation
- **Environment Variable**: `WEBHOOK_SECRET`

---

## 👤 Demo User Credentials

### Development Test User
- **Username**: `demotest`
- **Email**: `demotest@example.com`
- **Password**: `Demo@test1`
- **Enabled By**: `AUTH_DEV_ENABLED=true` (in auth-service)

---

## 🔗 Service Ports

| Service | Port | Protocol |
|---------|------|----------|
| API Gateway | 8080 | HTTP |
| User Service | 8081 | HTTP |
| Media Service | 8082 | HTTP |
| Feed Service | 8083 | HTTP |
| Auth Service | 8084 | HTTP |
| Messaging Service | 8087 | HTTP/WebSocket |
| Eureka Server | 8761 | HTTP |
| ML Model Service | 5000 | HTTP |

---

## 📝 Connection Examples

### PostgreSQL Connection (psql)

```bash
# Auth Database
psql -h localhost -p 5432 -U postgres -d authdb

# Media Database
psql -h localhost -p 5433 -U postgres -d mediadb

# User Database
psql -h localhost -p 5434 -U postgres -d userdb
```

### MongoDB Connection (mongosh)

```bash
# Connect to messaging database
mongosh mongodb://localhost:27017/messaging
```

### Redis Connection (redis-cli)

```bash
# Connect to Redis
redis-cli -h localhost -p 6379
```

### MinIO Connection (mc - MinIO Client)

```bash
# Configure MinIO client
mc alias set localminio http://localhost:9000 minioadmin minioadmin

# List buckets
mc ls localminio
```

---

## 🐳 Docker Commands

### Start All Services
```bash
docker-compose up -d
```

### Stop All Services
```bash
docker-compose down
```

### View Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f postgres-auth
docker-compose logs -f mongodb
docker-compose logs -f redis
```

### Reset Databases (⚠️ WARNING: Deletes all data)
```bash
docker-compose down -v
docker-compose up -d
```

### Access Database Containers
```bash
# PostgreSQL containers
docker exec -it postgres-auth psql -U postgres -d authdb
docker exec -it postgres-media psql -U postgres -d mediadb
docker exec -it postgres-user psql -U postgres -d userdb

# MongoDB container
docker exec -it mongodb mongosh messaging

# Redis container
docker exec -it redis redis-cli
```

---

## 🔍 H2 Console (Local Development)

When running services locally (not in Docker), H2 in-memory databases are used:

### Auth Service H2
- **URL**: `http://localhost:8084/h2-console`
- **JDBC URL**: `jdbc:h2:mem:authdb`
- **Username**: `sa`
- **Password**: (empty)

### Media Service H2
- **URL**: `http://localhost:8082/h2-console`
- **JDBC URL**: `jdbc:h2:mem:mediadb`
- **Username**: `sa`
- **Password**: (empty)

### User Service H2
- **URL**: `http://localhost:8081/h2-console`
- **JDBC URL**: `jdbc:h2:mem:userdb`
- **Username**: `sa`
- **Password**: (empty)

---

## 📊 Database Schema Information

### Data Persistence
- **PostgreSQL**: Data persists in Docker volumes
- **MongoDB**: Data persists in Docker volumes
- **Redis**: AOF persistence enabled
- **MinIO**: Data persists in Docker volumes
- **H2 (local dev)**: In-memory only (data lost on restart)

### Volumes
All database volumes are defined in `docker-compose.yml`:
- `postgres-auth-data`
- `postgres-media-data`
- `postgres-user-data`
- `mongodb-data`
- `redis-data`
- `minio-data`
- `rabbitmq-data`

To backup volumes:
```bash
# List volumes
docker volume ls

# Inspect volume
docker volume inspect postgres-auth-data

# Backup a volume
docker run --rm -v postgres-auth-data:/data -v $(pwd):/backup alpine tar czf /backup/postgres-auth-backup.tar.gz -C /data .

# Restore a volume
docker run --rm -v postgres-auth-data:/data -v $(pwd):/backup alpine tar xzf /backup/postgres-auth-backup.tar.gz -C /data
```

---

## 🌐 About 0.0.0.0 Binding

### Is `0.0.0.0` Causing Database Connection Issues?

**Short Answer: NO** - `0.0.0.0` is **correct and necessary** for Docker containers.

### What is `0.0.0.0`?

- `0.0.0.0` means "bind to all network interfaces"
- It allows services inside Docker containers to be accessible from outside the container
- **Used for**: Application services (server.address=0.0.0.0)
- **NOT used for**: Database connection strings

### Current Configuration (✅ CORRECT)

Your services are properly configured:

**Application Services (bind address):**
```properties
# In application-docker.properties files
server.address=0.0.0.0  # ✅ CORRECT - Makes Spring Boot listen on all interfaces
server.port=8084
```

**Database Connections (use service names):**
```properties
# ✅ CORRECT - Uses Docker service names, not 0.0.0.0
spring.datasource.url=jdbc:postgresql://postgres-auth:5432/authdb
spring.datasource.url=jdbc:postgresql://postgres-media:5432/mediadb
spring.datasource.url=jdbc:postgresql://postgres-user:5432/userdb
```

### Why This Works

1. **Inside Docker Network**: Services communicate using service names (e.g., `postgres-auth`, `mongodb`)
2. **From Host Machine**: Use `localhost` with mapped ports (e.g., `localhost:5432`)
3. **0.0.0.0 Binding**: Allows containers to accept connections from the Docker bridge network

### Common Mistakes (What NOT to Do)

❌ **WRONG** - Don't use `0.0.0.0` in database URLs:
```properties
spring.datasource.url=jdbc:postgresql://0.0.0.0:5432/authdb  # ❌ WILL FAIL
```

❌ **WRONG** - Don't use `127.0.0.1` inside containers:
```properties
server.address=127.0.0.1  # ❌ Won't be accessible from outside container
```

✅ **CORRECT** - Your current setup:
```properties
server.address=0.0.0.0                                        # ✅ Application bind address
spring.datasource.url=jdbc:postgresql://postgres-auth:5432/authdb  # ✅ Database connection
```

### Current Status

All services are running healthy (as of last check):
- ✅ postgres-auth: Up (healthy) - `0.0.0.0:5432->5432/tcp`
- ✅ postgres-media: Up (healthy) - `0.0.0.0:5433->5432/tcp`
- ✅ postgres-user: Up (healthy) - `0.0.0.0:5434->5432/tcp`
- ✅ mongodb: Up (healthy) - `0.0.0.0:27017->27017/tcp`
- ✅ redis: Up (healthy) - `0.0.0.0:6379->6379/tcp`

The `0.0.0.0` in the ports means Docker is binding to all interfaces on your host, which is correct!

### Troubleshooting Connection Issues

If you're experiencing connection problems, check:

1. **Verify containers are running**:
   ```bash
   docker-compose ps
   ```

2. **Check application logs**:
   ```bash
   docker-compose logs auth-service | tail -50
   docker-compose logs postgres-auth | tail -50
   ```

3. **Test database connectivity**:
   ```bash
   # From host machine
   psql -h localhost -p 5432 -U postgres -d authdb
   
   # Inside container
   docker exec -it postgres-auth psql -U postgres -d authdb
   ```

4. **Verify network connectivity**:
   ```bash
   # Check if service can reach database
   docker exec -it auth-service ping postgres-auth
   ```

---

## ⚠️ Security Notes

1. **Change Default Passwords**: The default passwords (`postgres`, `minioadmin`, `guest`) should be changed in production environments.

2. **JWT Secret**: Replace the JWT secret with a strong, randomly generated secret in production.

3. **Webhook Secrets**: Use strong, unique secrets for each environment.

4. **Network Isolation**: In production, databases should not be exposed on host ports. Use internal Docker networking only.

5. **Environment Variables**: Store sensitive credentials in environment variables or secrets management systems (e.g., Kubernetes secrets, AWS Secrets Manager).

6. **Database Users**: Create separate database users with minimal required privileges instead of using the `postgres` superuser.

7. **0.0.0.0 Binding in Production**: In production Kubernetes/cloud environments, use proper network policies and don't expose services directly to `0.0.0.0` on public interfaces.

---

## 📚 Additional Resources

- **Docker Compose File**: `docker-compose.yml`
- **Service Configs**: Each service's `application.properties` file
- **Documentation**: `docs/` directory
- **Quick Start**: `QUICKSTART.md`

---

*Last Updated: December 5, 2025*


# ✅ Docker Setup Complete with Redis & MinIO!

## Complete Infrastructure Summary

Successfully configured Docker and Docker Compose for all services including **Redis** and **MinIO**:

### Application Services (7)
- ✅ **eureka-server** (8761) - Service Discovery
- ✅ **api-gateway** (8080) - API Gateway
- ✅ **auth-service** (8084) - Authentication
- ✅ **user-service** (8081) - User Management
- ✅ **media-service** (8082) - Media Management
- ✅ **feed-service** (8083) - Feed Aggregation
- ✅ **ml-model** (5000) - ML Ranking (Python)

### Infrastructure Services (5)
- ✅ **postgres-auth** (5432) - Auth Database
- ✅ **postgres-media** (5433) - Media Database
- ✅ **postgres-user** (5434) - User Database
- ✅ **redis** (6379) - Caching & Session Management
- ✅ **minio** (9000/9001) - S3-Compatible Object Storage

## 🚀 Quick Start

```cmd
docker-start.bat
```

Wait 2-3 minutes for all services to start, then access:

## 📊 Service URLs

### Web Interfaces
| Service | URL | Credentials |
|---------|-----|-------------|
| Eureka Dashboard | http://localhost:8761 | - |
| API Gateway | http://localhost:8080 | - |
| MinIO Console | http://localhost:9001 | minioadmin/minioadmin |

### Application Services
| Service | Port | Health Check |
|---------|------|--------------|
| Eureka Server | 8761 | http://localhost:8761/actuator/health |
| API Gateway | 8080 | http://localhost:8080/actuator/health |
| Auth Service | 8084 | http://localhost:8084/actuator/health |
| User Service | 8081 | http://localhost:8081/actuator/health |
| Media Service | 8082 | http://localhost:8082/actuator/health |
| Feed Service | 8083 | http://localhost:8083/actuator/health |
| ML Model | 5000 | http://localhost:5000/health |

### Infrastructure Services
| Service | Port | Connection |
|---------|------|------------|
| PostgreSQL Auth | 5432 | postgres://postgres:postgres@localhost:5432/authdb |
| PostgreSQL Media | 5433 | postgres://postgres:postgres@localhost:5433/mediadb |
| PostgreSQL User | 5434 | postgres://postgres:postgres@localhost:5434/userdb |
| Redis | 6379 | redis://localhost:6379 |
| MinIO API | 9000 | http://localhost:9000 |
| MinIO Console | 9001 | http://localhost:9001 |

## 🔧 Key Features Added

### Redis Integration
- **Used by**: User Service for caching
- **Configuration**: `spring.cache.type=redis` in user-service
- **Connection**: `redis:6379` in Docker network
- **Data persistence**: Named volume `redis-data`
- **Health checks**: Redis ping command

### MinIO Integration
- **Used by**: Media Service for S3-compatible storage
- **Configuration**: 
  - `media.s3.simulate=false`
  - `media.s3.endpoint=http://minio:9000`
  - Credentials: minioadmin/minioadmin
- **Bucket**: `media-files`
- **Data persistence**: Named volume `minio-data`
- **Web Console**: Access at http://localhost:9001

## 📁 Complete Service Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                      API Gateway (8080)                      │
│              Routes to all microservices via Eureka          │
└─────────────────────────────────────────────────────────────┘
                              │
        ┌─────────────────────┼─────────────────────┐
        ▼                     ▼                     ▼
┌──────────────┐      ┌──────────────┐      ┌──────────────┐
│ Auth Service │      │ User Service │      │ Media Service│
│    (8084)    │      │    (8081)    │      │    (8082)    │
└──────┬───────┘      └──────┬───────┘      └──────┬───────┘
       │                     │                     │
       ▼                     ▼                     ▼
  ┌─────────┐          ┌─────────┐          ┌─────────┐
  │ PostgreSQL         │ PostgreSQL         │ PostgreSQL
  │  Auth DB │         │  User DB │         │ Media DB│
  │  (5432) │          │  (5434) │          │  (5433) │
  └─────────┘          └─────────┘          └─────────┘
                            │                     │
                            ▼                     ▼
                       ┌─────────┐          ┌─────────┐
                       │  Redis  │          │  MinIO  │
                       │ (6379)  │          │(9000/01)│
                       └─────────┘          └─────────┘

        ┌─────────────────────────────────────┐
        │        Feed Service (8083)          │
        │  Aggregates: User + Media + ML      │
        └─────────────────┬───────────────────┘
                          │
                          ▼
                   ┌──────────────┐
                   │  ML Model    │
                   │   (5000)     │
                   │   Python     │
                   └──────────────┘

        ┌─────────────────────────────────────┐
        │   Eureka Server (8761)              │
        │   Service Discovery for all         │
        └─────────────────────────────────────┘
```

## 🎯 Service Dependencies

### Startup Order
1. **Infrastructure** (parallel):
   - PostgreSQL databases (3)
   - Redis
   - MinIO

2. **Service Discovery**:
   - Eureka Server

3. **Core Services** (parallel):
   - Auth Service → postgres-auth + eureka
   - User Service → postgres-user + redis + eureka
   - Media Service → postgres-media + minio + eureka
   - ML Model (independent)

4. **Aggregation Service**:
   - Feed Service → user-service + media-service + ml-model + eureka

5. **Gateway**:
   - API Gateway → eureka (last to start)

## 📝 Configuration Updates

### User Service
```properties
# Redis caching enabled
spring.cache.type=redis
spring.data.redis.host=redis
spring.data.redis.port=6379
```

### Media Service
```properties
# MinIO S3-compatible storage
media.s3.simulate=false
media.s3.endpoint=http://minio:9000
media.s3.access-key=minioadmin
media.s3.secret-key=minioadmin
media.s3.bucket-name=media-files
```

## 🔍 Health Check Summary

All services include health checks:

```cmd
# Check all at once
docker-status.bat

# Or individually
curl http://localhost:8761/actuator/health  # Eureka
curl http://localhost:8080/actuator/health  # Gateway
curl http://localhost:8084/actuator/health  # Auth
curl http://localhost:8081/actuator/health  # User
curl http://localhost:8082/actuator/health  # Media
curl http://localhost:8083/actuator/health  # Feed
curl http://localhost:5000/health           # ML Model
docker exec redis redis-cli ping            # Redis
curl http://localhost:9000/minio/health/live # MinIO
```

## 💾 Data Persistence

All data is persisted in named Docker volumes:

```yaml
volumes:
  postgres-auth-data:    # Auth database
  postgres-media-data:   # Media database
  postgres-user-data:    # User database
  redis-data:            # Redis cache (AOF persistence)
  minio-data:            # MinIO object storage
```

To remove all data:
```cmd
docker-compose down -v
```

## 🛠️ Management Commands

### Validate Setup
```cmd
docker-validate.bat
```
Checks:
- Docker installation
- All Dockerfiles present
- All configuration files present
- Port availability (including 6379, 9000, 9001)

### Start Services
```cmd
docker-start.bat
```
Builds and starts all 12 containers.

### Check Status
```cmd
docker-status.bat
```
Shows container status and health of all services including Redis and MinIO.

### View Logs
```cmd
# All services
docker-compose logs -f

# Specific services
docker-compose logs -f redis
docker-compose logs -f minio
docker-compose logs -f media-service
docker-compose logs -f user-service
```

### Stop Services
```cmd
docker-stop.bat
```

### Clean Everything
```cmd
docker-clean.bat
```

## 🎨 MinIO Setup

After starting services, access MinIO Console at http://localhost:9001:

1. Login with: **minioadmin** / **minioadmin**
2. Create bucket: **media-files** (if not auto-created)
3. Configure access policies as needed
4. View uploaded media files through the UI

### MinIO CLI Usage (Optional)
```cmd
# Access MinIO container
docker exec -it minio sh

# Use mc (MinIO Client)
mc alias set local http://localhost:9000 minioadmin minioadmin
mc ls local/media-files
```

## 📊 Redis Usage

Redis is used for:
- **User Service**: Caching user profiles
- **Session Management**: (if enabled)
- **Rate Limiting**: (if implemented)

### Redis CLI Access
```cmd
# Access Redis CLI
docker exec -it redis redis-cli

# Common commands
PING
KEYS *
GET user:123
```

## 🔐 Security Notes

### Default Credentials (Change in Production!)
- **PostgreSQL**: postgres/postgres
- **MinIO**: minioadmin/minioadmin
- **Redis**: No password (localhost only)

### Production Recommendations
- Use secrets management (Docker secrets, Vault)
- Enable Redis authentication
- Configure MinIO with proper IAM policies
- Use TLS for all connections
- Implement network policies

## 🧪 Testing Checklist

After running `docker-start.bat`:

- [ ] All 12 containers running: `docker-compose ps`
- [ ] Eureka shows 6 services: http://localhost:8761
- [ ] All health checks pass: `docker-status.bat`
- [ ] Redis accessible: `docker exec redis redis-cli ping`
- [ ] MinIO console works: http://localhost:9001
- [ ] Media upload works (test via API)
- [ ] User cache works (check Redis keys)
- [ ] No errors in logs: `docker-compose logs`

## 📈 Resource Requirements

Recommended Docker Desktop settings:
- **Memory**: 10-12 GB (increased for Redis + MinIO)
- **CPUs**: 4-6 cores
- **Disk**: 20GB free space (for volumes)

## 🐛 Troubleshooting

### Redis Issues
```cmd
# Check Redis logs
docker-compose logs redis

# Test connection
docker exec redis redis-cli ping

# Restart Redis
docker-compose restart redis
```

### MinIO Issues
```cmd
# Check MinIO logs
docker-compose logs minio

# Access MinIO health
curl http://localhost:9000/minio/health/live

# Restart MinIO
docker-compose restart minio
```

### Media Service Can't Connect to MinIO
```cmd
# Verify MinIO is healthy
docker-compose ps minio

# Check network connectivity
docker exec media-service ping -c 3 minio

# Check environment variables
docker exec media-service env | grep MINIO
```

### User Service Can't Connect to Redis
```cmd
# Verify Redis is healthy
docker-compose ps redis

# Check network connectivity
docker exec user-service ping -c 3 redis

# Check Redis config
docker exec user-service env | grep REDIS
```

## 📚 Additional Resources

- **MinIO Documentation**: https://min.io/docs/minio/linux/index.html
- **Redis Documentation**: https://redis.io/documentation
- **Spring Data Redis**: https://spring.io/projects/spring-data-redis
- **AWS S3 SDK (MinIO compatible)**: https://aws.amazon.com/sdk-for-java/

## 🎉 Summary

Your complete microservices architecture now includes:

✅ **7 Application Services**
✅ **3 PostgreSQL Databases**
✅ **1 Redis Cache**
✅ **1 MinIO Object Storage**
✅ **1 Service Discovery (Eureka)**
✅ **1 API Gateway**

**Total: 12 Docker Containers** working together seamlessly!

### What's New:
- 🟢 **Redis** for caching in User Service
- 🟢 **MinIO** for S3-compatible object storage in Media Service
- 🟢 Updated dependencies and health checks
- 🟢 Complete service integration

### Next Steps:
1. Run `docker-start.bat`
2. Wait 2-3 minutes for startup
3. Check Eureka: http://localhost:8761
4. Access MinIO Console: http://localhost:9001
5. Test your APIs via Gateway: http://localhost:8080
6. Monitor logs: `docker-compose logs -f`

**Everything is ready to run! 🚀**


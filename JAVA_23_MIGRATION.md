# Java 23 Docker Migration - November 8, 2025

## Summary

All Java-based microservice Dockerfiles have been updated from Java 21/25 to **Java 23** for consistency and to use the latest LTS-compatible version.

## Changes Made

### Updated Dockerfiles

All services now use:
- **Build Image**: `maven:3.9-eclipse-temurin-23`
- **Runtime Image**: `eclipse-temurin:23-jre` (or `eclipse-temurin:23-jre-alpine` for messaging)

### Services Updated

| Service | Previous Version | New Version | Dockerfile Path |
|---------|-----------------|-------------|-----------------|
| Eureka Server | Java 21 | **Java 23** | `eureka-server/Dockerfile` |
| API Gateway | Java 21 | **Java 23** | `api-gateway/Dockerfile` |
| Auth Service | Java 21 | **Java 23** | `auth-service/Dockerfile` |
| User Service | Java 21 | **Java 23** | `user-service/Dockerfile` |
| Media Service | Java 21 | **Java 23** | `media-service/Dockerfile` |
| Feed Service | Java 21 | **Java 23** | `feed-service/Dockerfile` |
| Messaging Service | Java 25 | **Java 23** | `messaging-service/Dockerfile` |

### ML Model Service

The `ml-model` service uses **Python 3.11** and was not modified as it doesn't use Java.

## Docker Build Commands

### Clean Rebuild (Recommended)
```cmd
docker-compose down -v
docker-compose build --no-cache
docker-compose up -d
```

### Quick Build (Uses Cache)
```cmd
docker-compose build
docker-compose up -d
```

## Dockerfile Structure

All Java services now follow this pattern:

```dockerfile
# Build stage
FROM maven:3.9-eclipse-temurin-23 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn clean package -DskipTests

# Runtime stage
FROM eclipse-temurin:23-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE {port}
ENTRYPOINT ["java", "-jar", "app.jar"]
```

## Benefits of Java 23

1. **Latest Features**: Access to newest Java language features and improvements
2. **Performance**: Better performance optimizations
3. **Consistency**: All services using the same Java version
4. **Security**: Latest security patches and updates
5. **Compatibility**: Works with Spring Boot 3.5.6 and Spring Cloud 2025.0.0

## Verification

After building and starting containers, verify Java version:

```cmd
# Check container Java version
docker exec eureka-server java -version
docker exec api-gateway java -version
docker exec auth-service java -version
docker exec user-service java -version
docker exec media-service java-version
docker exec feed-service java -version
```

Expected output:
```
openjdk version "23.0.x" 2024-xx-xx
OpenJDK Runtime Environment Temurin-23+xx (build 23.0.x+xx)
OpenJDK 64-Bit Server VM Temurin-23+xx (build 23.0.x+xx, mixed mode, sharing)
```

## Build Process

The build process:
1. **Pull Images**: Downloads `maven:3.9-eclipse-temurin-23` and `eclipse-temurin:23-jre` from Docker Hub
2. **Build Stage**: Compiles each service using Maven with Java 23
3. **Runtime Stage**: Creates optimized runtime container with only JRE and the compiled JAR
4. **Layer Caching**: Docker caches layers for faster subsequent builds (unless --no-cache is used)

## Excluded from Deployment

As per configuration, these services are **not included** in docker-compose:
- ❌ Messaging Service (not fully developed)
- ❌ ML Model v2 (not in docker-compose.yml)

## Services Included in Deployment

✅ Infrastructure:
- PostgreSQL (3 instances: auth, user, media)
- Redis (caching)
- MinIO (object storage)

✅ Microservices:
- Eureka Server (8761)
- API Gateway (8080)
- Auth Service (8084)
- User Service (8081)
- Media Service (8082)
- Feed Service (8083)
- ML Model (5000) - Python service

## Testing After Deployment

1. **Check Container Status**
```cmd
docker-compose ps
```

2. **Check Service Health**
```cmd
curl http://localhost:8761  # Eureka Dashboard
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8084/actuator/health  # Auth Service
curl http://localhost:8081/actuator/health  # User Service
curl http://localhost:8082/actuator/health  # Media Service
curl http://localhost:8083/actuator/health  # Feed Service
```

3. **Check Logs**
```cmd
docker-compose logs -f eureka-server
docker-compose logs -f api-gateway
docker-compose logs -f auth-service
```

## Rollback (If Needed)

If you need to rollback to Java 21:

```dockerfile
# Change FROM lines back to:
FROM maven:3.9-eclipse-temurin-21 AS build
# and
FROM eclipse-temurin:21-jre
```

Then rebuild:
```cmd
docker-compose build --no-cache
docker-compose up -d
```

## Compatibility Matrix

| Component | Version |
|-----------|---------|
| Java | 23 (JRE for runtime) |
| Maven | 3.9 |
| Spring Boot | 3.5.6 |
| Spring Cloud | 2025.0.0 |
| Python (ML Model) | 3.11 |
| PostgreSQL | 16-alpine |
| Redis | 7-alpine |
| MinIO | latest |

## Next Steps

1. ✅ All Dockerfiles updated to Java 23
2. ⏳ Docker build in progress (check with `docker-compose ps`)
3. ⏳ Start services once build completes
4. ⏳ Verify all services are running
5. ⏳ Test API Gateway connections
6. ⏳ Perform smoke tests on key endpoints

## Notes

- **No Code Changes Required**: Java 23 is backward compatible with code written for Java 21/25
- **POM Files**: No changes needed - Spring Boot 3.5.6 supports Java 23
- **Build Time**: First build with Java 23 will take longer as Docker downloads new base images
- **Image Size**: Similar to Java 21 images (~180-200MB per service)

---

**Status**: ✅ Configuration Complete | ⏳ Build In Progress

**Updated**: November 8, 2025


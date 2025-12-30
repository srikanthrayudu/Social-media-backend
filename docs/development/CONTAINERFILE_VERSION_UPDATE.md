# Containerfile Version Update Summary

**Date:** December 23, 2025  
**Change:** Updated all Containerfiles to use Eclipse Temurin version 25 instead of version 21

## Changes Made

### 1. **comment-service/Containerfile**
- ✅ Build stage: `docker.io/library/maven:3.9-eclipse-temurin-25`
- ✅ Runtime stage: `docker.io/library/eclipse-temurin:25-jre-alpine`

### 2. **social-graph-service/Containerfile**
- ✅ Runtime stage: `docker.io/library/eclipse-temurin:25-jre-alpine`

## Already Using Version 25

The following services were already configured to use version 25:

### Java Services (Using JDK 25)
- ✅ **api-gateway**: `docker.io/library/maven:3.9-eclipse-temurin-25`
- ✅ **auth-service**: `docker.io/library/eclipse-temurin:25-jdk`
- ✅ **feed-service**: `docker.io/library/eclipse-temurin:25-jdk`
- ✅ **media-service**: `docker.io/library/eclipse-temurin:25-jdk`
- ✅ **messaging-service**: `docker.io/library/eclipse-temurin:25-jdk`
- ✅ **user-service**: `docker.io/library/eclipse-temurin:25-jdk`

### ML Model Service (Java/Spring Boot)
- ✅ **ml-model-v1**: `docker.io/library/maven:3.9-eclipse-temurin-25` (build) / `docker.io/library/eclipse-temurin:25-jre` (runtime)

## Verification

All Containerfiles now use:
- **Build images**: Either `maven:3.9-eclipse-temurin-25` or `eclipse-temurin:25-jdk`
- **Runtime images**: Either `eclipse-temurin:25-jre-alpine` or `eclipse-temurin:25-jdk`

## Benefits of Version 25

1. **Latest Java Features**: Access to the newest Java 25 features and improvements
2. **Security Updates**: Latest security patches and bug fixes
3. **Performance**: Improved JVM performance optimizations
4. **Consistency**: All services now use the same Java version

## Next Steps

You can now build and run your services with:
```bash
podman-compose up --build
```

Or for individual services:
```bash
podman build -t <service-name> -f <service-name>/Containerfile <service-name>/
```

---
**Status:** ✅ All Containerfiles updated to use Eclipse Temurin version 25


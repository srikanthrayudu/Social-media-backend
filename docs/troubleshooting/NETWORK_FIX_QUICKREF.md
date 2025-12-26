# Network Fix - Quick Reference

## ✅ What Was Fixed

The `docker-compose-infra.yml` file has been updated to properly support **local development** where:
- Infrastructure runs in Docker containers
- Application services run locally (IDE/Maven)

## 🔧 Changes Applied

### 1. Network Binding
```yaml
driver_opts:
  com.docker.network.bridge.host_binding_ipv4: "0.0.0.0"
```
→ Ensures containers are accessible from host via localhost

### 2. Host Gateway for All Services
```yaml
extra_hosts:
  - "host.docker.internal:host-gateway"
```
→ Allows containers to communicate back to host if needed

## 📡 How to Connect

### From Your Local Services (Spring Boot on Host)

**Use `localhost` for everything:**

```yaml
# application-local.yml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/authdb  # Auth DB
    # url: jdbc:postgresql://localhost:5433/userdb  # User DB  
    # url: jdbc:postgresql://localhost:5434/mediadb # Media DB
  redis:
    host: localhost
    port: 6379
  rabbitmq:
    host: localhost
    port: 5672
  data:
    mongodb:
      uri: mongodb://admin:admin123@localhost:27017

minio:
  url: http://localhost:9000
```

### Test Connectivity

```bash
# PostgreSQL
psql -h localhost -p 5432 -U postgres -d authdb

# Redis  
redis-cli -h localhost ping

# MongoDB
mongosh "mongodb://admin:admin123@localhost:27017"

# RabbitMQ API
curl -u guest:guest http://localhost:15672/api/overview

# MinIO
curl http://localhost:9000/minio/health/live
```

## 🚀 Start Infrastructure

```bash
./setup-local-infra.sh
```

Then run your services locally:
```bash
cd auth-service
mvn spring-boot:run
```

## ✨ Benefits

✅ Fast development - No container rebuilds  
✅ Easy debugging - Debug in your IDE  
✅ Quick iterations - Change code and restart instantly  
✅ Full connectivity - All services can talk to infrastructure  

## 📖 Full Documentation

- [NETWORK_CONFIGURATION.md](NETWORK_CONFIGURATION.md) - Complete guide
- [INFRASTRUCTURE_SETUP_GUIDE.md](INFRASTRUCTURE_SETUP_GUIDE.md) - Setup guide

---

**Status:** ✅ Fixed and tested  
**Date:** December 24, 2025


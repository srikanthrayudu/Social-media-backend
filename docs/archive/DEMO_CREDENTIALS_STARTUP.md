# Demo Credentials Startup Guide

## Overview

This guide ensures that demo credentials (`demotest/Demo@test1`) are properly initialized and validated across **ALL microservices** during startup.

## 🚀 Complete Startup Process

### Step 1: Start All Services

```bash
cd /home/srikanth-r/Desktop/social-media-backend
docker-compose up -d
```

### Step 2: Wait for Services to Initialize (Important!)

```bash
echo "Waiting for services to become healthy (60 seconds)..."
sleep 60
```

**Why wait?** The demo user creation happens during auth-service startup via the `DevDataInitializer` component. All services need time to:
- Start their databases
- Run schema migrations
- Initialize components
- Create demo user
- Sync user data across services

### Step 3: Validate Demo Credentials

```bash
./scripts/validate-demo-credentials.sh
```

This script will:
1. ✅ Check all services are running
2. ✅ Verify demo user was created in auth-service
3. ✅ Test authentication via API Gateway
4. ✅ Validate JWT token works across all services
5. ✅ Check user synchronization to user-service
6. ✅ Verify JWT secret consistency

## 📋 Demo User Creation Flow

### 1. Auth Service Initialization

When `auth-service` starts with `AUTH_DEV_ENABLED=true`:

```java
// DevDataInitializer.java runs on startup
@Override
public void run(String... args) {
    if (devAuthConfig.isEnabled()) {
        String username = "demotest";
        String email = "demotest@example.com";
        String password = "Demo@test1";
        
        // Register demo user
        AppUser demoUser = authService.register(username, password, email);
        log.info("✓ Demo user created successfully");
    }
}
```

**Logs to verify:**
```bash
docker logs auth-service | grep -i "demo user created"
```

Expected output:
```
✓ Demo user created successfully:
  Username: demotest
  Email: demotest@example.com
  Password: Demo@test1
```

### 2. User Synchronization Webhook

After demo user is created in auth-service:

```
Auth Service
    ↓ (creates user)
    ↓ (sends webhook)
User Service ← POST /internal/auth-events
    ↓ (creates user profile)
    ↓ (sends webhook)
Other Services ← POST /internal/user-sync
    ↓
Media, Feed, Messaging Services
(receive user sync data)
```

### 3. JWT Token Generation

When you login with demo credentials:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "demotest",
    "password": "Demo@test1"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "...",
  "user": {
    "id": "uuid-here",
    "username": "demotest",
    "email": "demotest@example.com"
  }
}
```

## 🔧 Configuration Across Services

### docker-compose.yml

All services must have consistent configuration:

```yaml
# Auth Service
auth-service:
  environment:
    - AUTH_DEV_ENABLED=true
    - AUTH_DEV_USERNAME=demotest
    - AUTH_DEV_EMAIL=demotest@example.com
    - AUTH_DEV_PASSWORD=Demo@test1
    - AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ

# API Gateway
api-gateway:
  environment:
    - JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ

# User Service
user-service:
  environment:
    - AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ

# Media Service
media-service:
  environment:
    - APP_SECURITY_ENABLED=true
    - AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ

# Feed Service
feed-service:
  environment:
    - AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ

# Messaging Service
messaging-service:
  environment:
    - AUTH_JWT_SECRET=a-very-long-secret-key-change-me-please-1234567890-ABCDEFGHIJKLMNOPQRSTUVWXYZ
```

## ✅ Validation Checklist

After startup, verify each service:

### 1. Auth Service
```bash
# Check demo user creation log
docker logs auth-service | grep -i "demo user created"

# Test login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

**Expected:** HTTP 200 with JWT token

### 2. User Service
```bash
# Check if user was synced
docker exec postgres-user psql -U postgres -d userdb -c \
  "SELECT id, username, email FROM users WHERE username='demotest';"
```

**Expected:** One row with demotest user

### 3. Media Service
```bash
# Get JWT token first, then test media service
TOKEN="your-jwt-token-here"
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/media/reels
```

**Expected:** HTTP 200 (empty array if no videos uploaded yet)

### 4. Feed Service
```bash
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/feed?page=0&size=10
```

**Expected:** HTTP 200 with feed data

### 5. Messaging Service
```bash
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/conversations
```

**Expected:** HTTP 200 with conversations

## 🐛 Troubleshooting

### Issue: Demo user not created

**Symptoms:**
- Login returns 401 Unauthorized
- No "demo user created" log in auth-service

**Solutions:**

1. Check if dev mode is enabled:
```bash
docker exec auth-service env | grep AUTH_DEV_ENABLED
# Should show: AUTH_DEV_ENABLED=true
```

2. Check credentials configuration:
```bash
docker exec auth-service env | grep -E "AUTH_DEV_(USERNAME|EMAIL|PASSWORD)"
```

3. Restart auth-service:
```bash
docker-compose restart auth-service
sleep 20
docker logs auth-service | grep -i demo
```

### Issue: 403 Forbidden when using JWT

**Symptoms:**
- Login works (200 OK)
- But API calls return 403 Forbidden

**Cause:** JWT secret mismatch between services

**Solution:**

1. Check all JWT secrets:
```bash
echo "Auth Service:"
docker exec auth-service env | grep AUTH_JWT_SECRET

echo "API Gateway:"
docker exec api-gateway env | grep JWT_SECRET

echo "Media Service:"
docker exec media-service env | grep AUTH_JWT_SECRET
```

2. Ensure they're all identical in docker-compose.yml

3. Restart all services:
```bash
docker-compose restart
```

### Issue: User not synchronized to User Service

**Symptoms:**
- Login works
- But user profile API returns 404

**Solutions:**

1. Check user-service logs for webhook:
```bash
docker logs user-service | grep -i "auth-events\|webhook"
```

2. Verify user-service URL in auth-service:
```bash
docker exec auth-service env | grep USER_SERVICE_URL
```

3. Check if user exists in database:
```bash
docker exec postgres-user psql -U postgres -d userdb -c \
  "SELECT * FROM users WHERE username='demotest';"
```

4. If not, manually trigger sync:
```bash
# This requires calling auth-service internal webhook endpoint
# Usually happens automatically on user creation
```

## 📊 Complete Validation Example

```bash
#!/bin/bash

# Complete validation workflow
cd /home/srikanth-r/Desktop/social-media-backend

# 1. Start services
echo "Starting services..."
docker-compose up -d

# 2. Wait for initialization
echo "Waiting 60 seconds for services to initialize..."
sleep 60

# 3. Run validation script
echo "Running validation..."
./scripts/validate-demo-credentials.sh

# 4. If validation passes, run content generator
if [ $? -eq 0 ]; then
    echo "Validation successful! Running content generator..."
    cd content-generator-testing
    ./mvnw spring-boot:run
else
    echo "Validation failed! Please check the errors above."
fi
```

## 🎯 Expected Results

After successful startup and validation:

1. ✅ Auth Service: Demo user created
2. ✅ User Service: Demo user synced
3. ✅ API Gateway: Routes working
4. ✅ All Services: JWT validation working
5. ✅ Content Generator: Can upload videos

## 📝 Quick Reference

### Demo Credentials
```
Username: demotest
Email:    demotest@example.com
Password: Demo@test1
```

### Quick Test
```bash
# Get token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | jq -r '.token')

echo "JWT Token: $TOKEN"

# Test media service
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/media/reels | jq
```

### Validation Script
```bash
./scripts/validate-demo-credentials.sh
```

This script provides comprehensive validation and will tell you exactly what's working and what needs to be fixed.

---

**Last Updated:** December 3, 2025  
**Author:** System Administrator


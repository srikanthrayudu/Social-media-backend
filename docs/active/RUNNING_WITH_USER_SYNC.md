# Running Content Generator with User Sync

This guide shows you how to run the complete system with automatic user synchronization between auth-service and media-service.

## 🎯 What Was Fixed

The **403 Forbidden** error you were getting was because:
- Media-service was validating if the creator exists
- But there was no sync mechanism from auth-service to media-service
- So newly registered users weren't recognized

**Solution Implemented:**
- When a user registers in auth-service, it sends a webhook to media-service
- Media-service caches the user data locally
- When uploading content, media-service validates against this cache
- No more 403 errors! ✅

## 📋 Prerequisites

1. **Java 25** installed
2. **Maven** (included via mvnw)
3. **PostgreSQL** (for auth-service and media-service databases)
   - OR use H2 in-memory database (default for local dev)

## 🚀 Quick Start (3 Steps)

### Step 1: Start All Services

```bash
cd /home/srikanth-r/Desktop/social-media-backend
./run-all-local.sh
```

This will start:
- **Auth Service** (port 8084)
- **Media Service** (port 8082)
- **API Gateway** (port 8080)

Wait for all services to be healthy (~70 seconds total).

### Step 2: Register Test User

```bash
./test-user-registration.sh
```

This will:
- Register user "testuser" with password "Test@9Secure!"
- Verify the webhook sync works
- Test that media-service recognizes the user

### Step 3: Run Content Generator

```bash
cd content-generator-testing
./mvnw spring-boot:run
```

The content generator will:
1. Authenticate as testuser
2. Get a JWT token
3. Generate 5 test reels with random metadata
4. Upload them through API Gateway → Media Service
5. ✅ All uploads should succeed!

## 🛑 Stopping Services

```bash
cd /home/srikanth-r/Desktop/social-media-backend
./stop-all-local.sh
```

## 📊 Verifying Everything Works

### Check Service Health

```bash
# Auth Service
curl http://localhost:8084/actuator/health

# Media Service
curl http://localhost:8082/actuator/health

# API Gateway
curl http://localhost:8080/actuator/health
```

### View Logs

```bash
# Logs are in ./logs/
tail -f logs/auth-service.log
tail -f logs/media-service.log
tail -f logs/api-gateway.log
```

### Check for Webhook Events

In the media-service logs, you should see:
```
📨 Received auth event webhook: USER_REGISTERED (ID: ...)
✅ User 2 registered and cached from auth event
```

## 🔧 Configuration

### Default Credentials (Content Generator)

Located in: `content-generator-testing/src/main/java/com/pm/contentgeneratortesting/config/ContentGenProperties.java`

```java
private String authUsername = "testuser";
private String authPassword = "Test@9Secure!";
```

### Webhook Configuration

**Auth Service** sends webhooks to:
```yaml
AUTH_WEBHOOK_TARGET_SERVICES: http://media-service:8082/internal/auth-events
```

**Media Service** receives webhooks at:
```
POST /internal/auth-events
```

## 🐛 Troubleshooting

### Issue: 401 Unauthorized

**Problem:** Content generator can't authenticate

**Solution:**
```bash
# Make sure auth-service is running
curl http://localhost:8084/actuator/health

# Register the user manually
curl -X POST http://localhost:8084/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "testuser@example.com",
    "password": "Test@9Secure!",
    "name": "Test User"
  }'
```

### Issue: 403 Forbidden (Creator does not exist)

**Problem:** Webhook sync didn't work

**Check media-service logs:**
```bash
grep "USER_REGISTERED" logs/media-service.log
```

**Manual Fix:**
```bash
# Restart media-service
./stop-all-local.sh
./run-all-local.sh

# Re-register user (or login again to trigger cache refresh)
```

### Issue: Port Already in Use

**Problem:** Service can't start because port is occupied

**Solution:**
```bash
# Find process using the port
lsof -i :8080
lsof -i :8082
lsof -i :8084

# Kill the process
kill -9 <PID>

# Or use the stop script
./stop-all-local.sh
```

## 📝 Technical Details

### User Sync Flow

```
┌─────────────────┐
│  Auth Service   │
│  (port 8084)    │
└────────┬────────┘
         │ 1. User Registers
         │
         ├─────────────────────────────────────┐
         │ 2. Send USER_REGISTERED webhook     │
         │    POST /internal/auth-events       │
         │    {                                │
         │      eventType: "USER_REGISTERED",  │
         │      userId: "2",                   │
         │      metadata: {                    │
         │        username: "testuser",        │
         │        email: "test@example.com",   │
         │        name: "Test User"            │
         │      }                              │
         │    }                                │
         ▼                                     ▼
┌─────────────────┐                  ┌─────────────────┐
│  User Service   │                  │  Media Service  │
│  (port 8081)    │                  │  (port 8082)    │
└─────────────────┘                  └────────┬────────┘
                                              │
                                              │ 3. Cache User Data
                                              │    UserSyncReceiverController
                                              │    stores in ConcurrentHashMap
                                              │
                                              │ 4. When Upload Happens
                                              │    UserServiceClient.userExists()
                                              │    checks cache first ✅
                                              │
                                              ▼
                                     Upload Succeeds!
```

### Webhook Security

- Webhooks use HMAC-SHA256 signatures
- Secret: `production-auth-webhook-secret-2025` (configurable)
- Signature sent in header: `X-Webhook-Signature`

### Cache Implementation

**Location:** `UserSyncReceiverController.java`
- Uses `ConcurrentHashMap` for thread-safe caching
- Stores user data: username, name, email, active status
- Falls back to HTTP call if user not in cache

## 🎉 Success Indicators

When everything works, you'll see:

1. **Content Generator Output:**
```
✅ Authenticated successfully
✅ JWT token received
🎬 Generating reel 1/5...
✅ Reel uploaded successfully (ID: 123)
```

2. **Media Service Logs:**
```
📥 Received auth event: USER_REGISTERED for user: 2
✅ User 2 registered and cached from auth event
✅ Upload request for creator: 2, title: Dance Gaming Music #522
```

3. **No 403 Errors!** 🎊

## 📚 Additional Resources

- **Auth Service API:** http://localhost:8084/swagger-ui.html
- **Media Service API:** http://localhost:8082/swagger-ui.html
- **API Gateway:** http://localhost:8080

Enjoy your synchronized microservices! 🚀


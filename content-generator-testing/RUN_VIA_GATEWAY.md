# Running Content Generator Testing

## Quick Start

### Prerequisites
- All Docker services running: `docker-compose up -d`
- Wait 60 seconds for services to be healthy

### Method 1: Using the Automated Script (Recommended)

```bash
./scripts/run-content-generator-via-gateway.sh
```

This script will:
1. ✅ Check if all required services are running
2. 🔑 Test authentication with demo credentials (demotest/Demo@test1)
3. 🏗️  Build the content-generator-testing service
4. 🚀 Run the content generator
5. 📊 Upload 5 test videos through API Gateway

### Method 2: Manual Run

```bash
cd content-generator-testing
./mvnw spring-boot:run
```

## Configuration

The content-generator-testing is configured to:
- ✅ **Use API Gateway** (http://localhost:8080) - NOT direct service access
- ✅ **Authenticate first** using demo credentials
- ✅ **Route all uploads** through `/api/media/reels` via gateway
- ✅ **Include JWT token** in all requests

### Key Configuration (application.properties)

```properties
# Must go through API Gateway
contentgen.use-gateway=true
contentgen.gateway-base-url=http://localhost:8080
contentgen.path=/api/media/reels

# Authentication through API Gateway
contentgen.authenticate-first=true
contentgen.auth-service-url=http://localhost:8080  # API Gateway, not auth-service directly!
contentgen.auth-username=demotest
contentgen.auth-password=Demo@test1

# Upload settings
contentgen.count=5
contentgen.concurrent=1
contentgen.delay-millis=500
contentgen.video-duration-seconds=60
```

## Flow Diagram

```
Content Generator
       ↓
   [Authenticate]
       ↓
  API Gateway:8080 → /api/auth/login
       ↓
  Auth Service:8084
       ↓
   [Receive JWT Token]
       ↓
   [Upload Videos]
       ↓
  API Gateway:8080 → /api/media/reels
  (with JWT in Authorization header)
       ↓
  Media Service:8082
       ↓
   [Process & Store]
```

## Troubleshooting

### 403 Forbidden Error

**Problem:** Getting 403 when uploading videos

**Solutions:**
1. Verify authentication is working:
   ```bash
   curl -X POST http://localhost:8080/api/auth/login \
     -H "Content-Type: application/json" \
     -d '{"identifier":"demotest","password":"Demo@test1"}'
   ```

2. Check if security is enabled on media-service:
   ```bash
   docker exec media-service env | grep APP_SECURITY_ENABLED
   # Should show: APP_SECURITY_ENABLED=true
   ```

3. Verify JWT secret is consistent across services:
   ```bash
   docker exec auth-service env | grep AUTH_JWT_SECRET
   docker exec media-service env | grep AUTH_JWT_SECRET
   docker exec api-gateway env | grep JWT_SECRET
   # All should have the same value
   ```

### 401 Unauthorized Error

**Problem:** Authentication failing

**Solutions:**
1. Check if demo user was created:
   ```bash
   docker logs auth-service | grep -i "demo\|created user"
   ```

2. Verify demo user credentials in docker-compose.yml:
   ```bash
   grep -A 3 "AUTH_DEV" docker-compose.yml
   ```

3. Restart auth-service:
   ```bash
   docker-compose restart auth-service
   sleep 20
   ```

### Connection Timeout

**Problem:** Cannot connect to API Gateway

**Solutions:**
1. Check if API Gateway is running:
   ```bash
   docker ps | grep api-gateway
   ```

2. Check API Gateway health:
   ```bash
   curl http://localhost:8080/actuator/health
   ```

3. Check API Gateway logs:
   ```bash
   docker logs api-gateway --tail 50
   ```

## Expected Output

When running successfully, you should see:

```
Content generator starting: count=5, concurrent=1, delay=500ms -> http://localhost:8080/api/media/reels
Using API Gateway: http://localhost:8080
Authenticating with auth-service...
Logging in with credentials: username=demotest
✓ Authentication successful
✓ JWT Token received
Generating 60s (1.0 minute) test video
✓ Upload successful: reel-id-1
✓ Upload successful: reel-id-2
✓ Upload successful: reel-id-3
✓ Upload successful: reel-id-4
✓ Upload successful: reel-id-5
Content generator finished
```

## Verify Uploads

After running, verify the uploads:

```bash
# Get a JWT token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | jq -r '.token')

# List uploaded reels
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/media/reels | jq
```

## Important Notes

⚠️ **Always use API Gateway** - The content-generator must authenticate and upload through the API Gateway, not directly to services.

⚠️ **Demo credentials only** - These credentials (demotest/Demo@test1) are for development/testing only.

⚠️ **Security enabled** - Media service has JWT validation enabled (`APP_SECURITY_ENABLED=true`), so authentication is required.

## Architecture

The content-generator-testing is a **client application** that:
- Runs **outside** Docker (on your host machine)
- Connects **through** API Gateway (like a real frontend would)
- Uses **proper JWT authentication**
- Tests the **full authentication and upload flow**

This simulates real-world usage where clients must authenticate via API Gateway before accessing protected resources.

---

**Last Updated:** December 3, 2025


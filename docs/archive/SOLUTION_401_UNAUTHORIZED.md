# SOLUTION: 401 Unauthorized Error in Content Generator

## Problem Identified

Your content-generator-testing is getting **401 UNAUTHORIZED** errors because:

1. ❌ It's trying to authenticate with `demotest/Demo@test1`
2. ❌ Authentication is **FAILING** (returning 401)
3. ❌ The code catches the error and continues **WITHOUT a JWT token**
4. ❌ When it tries to upload videos without a token, API Gateway rejects it with 401

**Evidence from your logs:**
```
WARN: No authentication configured! Gateway may reject the request.
Response 401 UNAUTHORIZED on POST request for "http://localhost:8080/api/media/reels"
```

## Root Cause

The authentication failure at `POST http://localhost:8080/api/auth/login` means ONE of these:

### Option A: Services Not Running
Docker containers are not started or not healthy.

### Option B: Demo User Not Created
Auth-service started but didn't create the demo user.

### Option C: Services Not Ready
Services are running but API Gateway/Auth-service aren't ready yet.

## Complete Fix - Step by Step

### Step 1: Verify Docker is Running

```bash
docker ps
```

**Expected:** You should see 14+ containers running including:
- api-gateway
- auth-service
- media-service
- postgres-auth
- etc.

**If NO containers:** Start them:
```bash
cd /home/srikanth-r/Desktop/social-media-backend
docker-compose up -d
```

### Step 2: Wait for Services to Initialize

**CRITICAL:** Services need time to start!

```bash
# Wait 60 seconds minimum
sleep 60
```

### Step 3: Verify Demo User Was Created

```bash
docker logs auth-service 2>&1 | grep -i "demo user created"
```

**Expected Output:**
```
✓ Demo user created successfully:
  Username: demotest
  Email: demotest@example.com
  Password: Demo@test1
```

**If NOT Found:**

Check environment variables:
```bash
docker exec auth-service env | grep -E "AUTH_DEV_(ENABLED|USERNAME|PASSWORD)"
```

Should show:
```
AUTH_DEV_ENABLED=true
AUTH_DEV_USERNAME=demotest
AUTH_DEV_PASSWORD=Demo@test1
```

**If variables are missing or wrong:**
1. Check `docker-compose.yml` has the correct environment variables
2. Restart auth-service:
   ```bash
   docker-compose restart auth-service
   sleep 30
   docker logs auth-service | grep -i demo
   ```

### Step 4: Test Authentication Manually

```bash
curl -v -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

**Expected HTTP 200 Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "...",
  "user": {
    "id": 1,
    "username": "demotest",
    "email": "demotest@example.com"
  }
}
```

**If HTTP 401:** Demo user doesn't exist or wrong credentials

**If Connection Timeout:** API Gateway not responding - wait longer or check logs

### Step 5: Fix If Demo User Doesn't Exist

If authentication still fails, the demo user might not be in the database:

```bash
# Check database directly
docker exec postgres-auth psql -U postgres -d authdb -c \
  "SELECT id, username, email FROM app_users WHERE username='demotest';"
```

**If user NOT found:**

Option A - Restart auth-service:
```bash
docker-compose restart auth-service
sleep 30
```

Option B - Nuclear: Reset database:
```bash
docker-compose down auth-service postgres-auth
docker volume rm social-media-backend_postgres-auth-data
docker-compose up -d
sleep 60
docker logs auth-service | grep -i "demo user created"
```

### Step 6: Run Content Generator After Fix

Once authentication works (Step 4 returns HTTP 200), run:

```bash
cd /home/srikanth-r/Desktop/social-media-backend/content-generator-testing
./mvnw spring-boot:run
```

**Expected Success Output:**
```
Authenticating with auth-service...
Logging in with credentials: username=demotest
Successfully authenticated. Token received: eyJhbGciOiJIUzI1NiI...
✅ Authentication successful! JWT token obtained.
Using JWT token authentication
Generating 60s test video #1...
✓ Upload successful
```

## Automated Fix Script

Run this to automatically diagnose and fix:

```bash
cd /home/srikanth-r/Desktop/social-media-backend
./scripts/fix-401-error.sh
```

## Quick Checklist

Run these commands in order:

```bash
# 1. Navigate to project
cd /home/srikanth-r/Desktop/social-media-backend

# 2. Start services
docker-compose up -d

# 3. Wait (IMPORTANT!)
sleep 60

# 4. Check demo user
docker logs auth-service | grep -i "demo user created"

# 5. Test auth
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'

# 6. If HTTP 200, run content generator
cd content-generator-testing
./mvnw spring-boot:run
```

## Common Mistakes

### ❌ Not Waiting Long Enough
Services need 60+ seconds to start. If you run content-generator too soon, auth-service isn't ready yet.

**Solution:** Always `sleep 60` after `docker-compose up -d`

### ❌ Demo User Not Created
If `AUTH_DEV_ENABLED` is not set to `true` in docker-compose.yml, demo user won't be created.

**Solution:** Check docker-compose.yml and restart auth-service

### ❌ Wrong Port for Auth
Content-generator is configured to authenticate through API Gateway (port 8080), not directly to auth-service (8084).

**Solution:** This is correct! Keep `contentgen.auth-service-url=http://localhost:8080`

## Verification

After fixing, you should see these logs in content-generator:

✅ **Good Logs (Authentication Working):**
```
Authenticating with auth-service...
Successfully authenticated. Token received: eyJ...
✅ Authentication successful! JWT token obtained.
Using JWT token authentication
HTTP POST http://localhost:8080/api/media/reels
Response 200 OK
✓ Upload successful
```

❌ **Bad Logs (Authentication Failing):**
```
Authenticating with auth-service...
Authentication failed: 401 Unauthorized
No authentication configured! Gateway may reject the request.
HTTP POST http://localhost:8080/api/media/reels
Response 401 UNAUTHORIZED
```

## Summary

Your 401 error is happening because:
1. Content-generator tries to authenticate
2. Authentication fails (returns 401)
3. It continues without a token
4. Uploads fail with 401

**Fix:** Ensure demo user exists and auth-service is responding, then authentication will succeed and uploads will work.

---

**Still stuck?** Check:
- [FIX_401_ERROR.md](FIX_401_ERROR.md) - Quick fix guide
- [EXECUTION_CHECKLIST.md](EXECUTION_CHECKLIST.md) - Complete troubleshooting
- Run: `./scripts/diagnose-401-error.sh` for detailed diagnosis


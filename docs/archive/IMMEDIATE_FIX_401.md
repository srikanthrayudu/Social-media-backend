# IMMEDIATE FIX: 401 Unauthorized Error

## The Problem

Authentication is failing with HTTP 401 because the demo user doesn't exist in the database.

## IMMEDIATE ACTION - Run This Now

```bash
cd /home/srikanth-r/Desktop/social-media-backend
./scripts/fix-demo-user-401.sh
```

This script will:
1. ✅ Restart auth-service to trigger demo user creation
2. ✅ Check logs to verify creation
3. ✅ Query database to confirm user exists
4. ✅ If not found, create user via register endpoint
5. ✅ Test authentication to confirm fix

---

## Manual Fix (If Script Doesn't Work)

### Option 1: Restart Auth Service

```bash
cd /home/srikanth-r/Desktop/social-media-backend

# Restart auth-service
docker-compose restart auth-service

# Wait for it to start
sleep 30

# Check if demo user was created
docker logs auth-service | grep -i "demo user created"

# Test authentication
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

### Option 2: Create User Manually

```bash
# Register the demo user manually
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demotest",
    "email": "demotest@example.com",
    "password": "Demo@test1"
  }'

# Test login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

### Option 3: Nuclear Option (Reset Database)

```bash
# Stop auth services
docker-compose down auth-service postgres-auth

# Remove database volume
docker volume rm social-media-backend_postgres-auth-data

# Restart everything
docker-compose up -d

# Wait for initialization
sleep 60

# Check demo user
docker logs auth-service | grep -i "demo user created"
```

---

## Verify Fix Worked

After running the fix, verify authentication works:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

**Expected:** HTTP 200 with JWT token

---

## After Fix: Run Content Generator

Once authentication returns HTTP 200:

```bash
cd content-generator-testing
./mvnw spring-boot:run
```

You should see:
```
✅ Authentication successful! JWT token obtained.
Using JWT token authentication
Generating 60s test video #1...
✓ Upload successful
```

---

## Why This Happened

The configuration is correct, but:
- DevDataInitializer may have encountered an error during startup
- Database may have been reset
- Auth-service may have started before database was ready

The fix script will recreate the demo user regardless of the reason.

---

**RUN THE FIX SCRIPT NOW:**

```bash
cd /home/srikanth-r/Desktop/social-media-backend
./scripts/fix-demo-user-401.sh
```

This will resolve your 401 error! 🎯


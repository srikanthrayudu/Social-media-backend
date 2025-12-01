# 401 Unauthorized Error - Quick Fix Guide

## Problem
You're getting `401 UNAUTHORIZED` error when running content-generator-testing.

## Quick Solution

Run this automated fix script:

```bash
cd /home/srikanth-r/Desktop/social-media-backend
./scripts/fix-401-error.sh
```

This will:
1. ✅ Check Docker is running
2. ✅ Start all services
3. ✅ Wait for initialization
4. ✅ Verify demo user creation
5. ✅ Test authentication
6. ✅ Fix the issue automatically

## Manual Fix

If the automated script doesn't work, try these steps:

### Step 1: Ensure Services Are Running

```bash
cd /home/srikanth-r/Desktop/social-media-backend
docker-compose up -d
sleep 60  # IMPORTANT: Wait for services to start
```

### Step 2: Check Demo User Was Created

```bash
docker logs auth-service | grep -i "demo user created"
```

**Expected:** You should see:
```
✓ Demo user created successfully:
  Username: demotest
  Email: demotest@example.com
  Password: Demo@test1
```

**If NOT found:** Demo user wasn't created. Restart auth-service:
```bash
docker-compose restart auth-service
sleep 20
docker logs auth-service | grep -i demo
```

### Step 3: Test Authentication Manually

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

**Expected:** HTTP 200 with a JWT token

**If 401:** Demo user doesn't exist or wrong credentials

### Step 4: Nuclear Option (If Nothing Else Works)

Reset the auth database completely:

```bash
docker-compose down auth-service postgres-auth
docker volume rm social-media-backend_postgres-auth-data
docker-compose up -d
sleep 60
docker logs auth-service | grep -i "demo user created"
```

## Common Causes

### Cause 1: Services Not Running
**Solution:** Start with `docker-compose up -d`

### Cause 2: Not Waiting Long Enough
**Solution:** Services need 60+ seconds to initialize. Always `sleep 60` after starting.

### Cause 3: Demo User Not Created
**Solution:** Check `docker-compose.yml` has:
```yaml
auth-service:
  environment:
    - AUTH_DEV_ENABLED=true
    - AUTH_DEV_USERNAME=demotest
    - AUTH_DEV_PASSWORD=Demo@test1
    - AUTH_DEV_EMAIL=demotest@example.com
```

### Cause 4: Database Corruption
**Solution:** Remove and recreate postgres volume (see Nuclear Option above)

## Diagnostic Script

For detailed diagnosis:

```bash
./scripts/diagnose-401-error.sh
```

This will check:
- Docker status
- Container status
- Service health
- Demo user existence
- Authentication endpoint

## After Fixing

Once authentication works, run:

```bash
cd content-generator-testing
./mvnw spring-boot:run
```

You should see:
```
✓ Authentication successful
JWT Token received
Generating 60s test video #1...
✓ Upload successful
```

---

**Need more help?** Check [EXECUTION_CHECKLIST.md](EXECUTION_CHECKLIST.md) for complete troubleshooting guide.


# 🔄 COMPLETE MICROSERVICES SYNCHRONIZATION GUIDE

## ✅ **What This Solves**

This guide provides a complete solution for synchronizing ALL microservices and ensuring:
- ✅ All databases exist and are properly configured
- ✅ Demo user exists in ALL services (auth-service, user-service, media-service)
- ✅ User is marked as ACTIVE
- ✅ All services have cleared caches
- ✅ Authentication works
- ✅ Content uploads work (no more 403 errors)

---

## 🚀 **ONE-COMMAND FIX**

```bash
cd /home/srikanth-r/Desktop/social-media-backend
./scripts/sync-all-microservices.sh
```

This script will automatically:
1. ✅ Check all databases exist (create if missing)
2. ✅ Create demo user in auth-service
3. ✅ Sync demo user to user-service
4. ✅ Set user as ACTIVE
5. ✅ Restart all services to clear caches
6. ✅ Verify everything is working
7. ✅ Test authentication
8. ✅ Test user existence endpoints

---

## 📋 **What Gets Synced**

### Databases Created/Verified:
- **postgres-auth** → `authdb`
- **postgres-user** → `userdb`
- **postgres-media** → `mediadb`

### User Data Synced:
- **Auth-Service** → User registered with credentials
- **User-Service** → User profile created (ID: 1, username: demotest, active: true)
- **Media-Service** → Cache cleared to recognize new user
- **Feed-Service** → Cache cleared to recognize new user
- **Messaging-Service** → Cache cleared to recognize new user

### Services Restarted:
- user-service
- media-service
- feed-service
- messaging-service

---

## 🔍 **Manual Verification Steps**

After running the sync script, verify everything manually:

### 1. Check Databases Exist

```bash
# Auth database
docker exec postgres-auth psql -U postgres -lqt | grep authdb

# User database
docker exec postgres-user psql -U postgres -lqt | grep userdb

# Media database
docker exec postgres-media psql -U postgres -lqt | grep mediadb
```

### 2. Check User Exists in All Databases

```bash
# Auth-service database
docker exec postgres-auth psql -U postgres -d authdb -c \
  "SELECT id, username, email FROM app_users WHERE username='demotest';"

# User-service database
docker exec postgres-user psql -U postgres -d userdb -c \
  "SELECT id, username, email, name, active FROM users WHERE username='demotest';"
```

### 3. Test Authentication

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
  
# Should return HTTP 200 with JWT token
```

### 4. Test User Existence

```bash
# Test user-service endpoint
curl http://localhost:8081/users/1/exists
# Should return: true

# Test user profile endpoint
curl http://localhost:8081/users/1
# Should return: {"id":1,"username":"demotest",...}
```

### 5. Run Content-Generator

```bash
cd content-generator-testing
./mvnw spring-boot:run
```

**Expected output:**
```
✅ Authentication successful! Using creatorId: 1
Generating test video...
Response 200 OK  ← NO MORE 403!
✓ Upload successful: reel-abc123
```

---

## 🛠️ **Manual Sync Commands**

If you prefer to run steps manually:

### Step 1: Create Databases

```bash
docker exec postgres-auth psql -U postgres -c "CREATE DATABASE authdb;"
docker exec postgres-user psql -U postgres -c "CREATE DATABASE userdb;"
docker exec postgres-media psql -U postgres -c "CREATE DATABASE mediadb;"
```

### Step 2: Register User in Auth-Service

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"demotest","email":"demotest@example.com","password":"Demo@test1"}'
```

### Step 3: Sync User to User-Service

```bash
docker exec postgres-user psql -U postgres -d userdb << 'EOF'
INSERT INTO users (
    id, username, email, name, bio, active, created_at, updated_at
) VALUES (
    1, 'demotest', 'demotest@example.com', 'Demo Test User',
    'Demo user for testing', true, NOW(), NOW()
) ON CONFLICT (id) DO UPDATE SET 
    username = 'demotest',
    email = 'demotest@example.com',
    name = 'Demo Test User',
    active = true,
    updated_at = NOW();
EOF
```

### Step 4: Restart Services

```bash
docker-compose restart user-service media-service feed-service messaging-service
sleep 45
```

### Step 5: Verify

```bash
# Test authentication
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'

# Test user exists
curl http://localhost:8081/users/1/exists
```

---

## 🔧 **Troubleshooting**

### Problem: "Database already exists" error

**Solution:** This is fine - the script handles this gracefully.

### Problem: User sync fails

**Solution:**
```bash
# Check if users table exists
docker exec postgres-user psql -U postgres -d userdb -c "\dt"

# If table doesn't exist, restart user-service to trigger migration
docker-compose restart user-service
sleep 30

# Then run sync again
./scripts/sync-all-microservices.sh
```

### Problem: Services not healthy

**Solution:**
```bash
# Check service logs
docker logs user-service --tail 50
docker logs media-service --tail 50
docker logs auth-service --tail 50

# Restart unhealthy service
docker-compose restart <service-name>
```

### Problem: Still getting 403 errors

**Solution:**
```bash
# 1. Ensure user is active
docker exec postgres-user psql -U postgres -d userdb -c \
  "UPDATE users SET active = true WHERE id = 1;"

# 2. Clear media-service cache
docker-compose restart media-service
sleep 30

# 3. Test user exists endpoint
curl http://localhost:8081/users/1/exists
# Must return: true

# 4. If endpoint doesn't exist, check user-service logs
docker logs user-service | grep -i "endpoint\|mapping"
```

---

## 📊 **Sync Status Checklist**

Use this checklist to verify everything is synced:

- [ ] **Databases exist**
  - [ ] authdb
  - [ ] userdb
  - [ ] mediadb

- [ ] **User exists in databases**
  - [ ] auth-service (app_users table)
  - [ ] user-service (users table)

- [ ] **User is active**
  - [ ] `active = true` in user-service

- [ ] **Services are healthy**
  - [ ] auth-service (8084)
  - [ ] user-service (8081)
  - [ ] media-service (8082)
  - [ ] feed-service (8083)
  - [ ] messaging-service (8087)
  - [ ] api-gateway (8080)

- [ ] **Authentication works**
  - [ ] Login returns HTTP 200
  - [ ] JWT token is valid

- [ ] **User validation works**
  - [ ] `/users/1/exists` returns `true`
  - [ ] `/users/1` returns user profile

- [ ] **Content uploads work**
  - [ ] No 401 errors (authentication)
  - [ ] No 403 errors (user validation)
  - [ ] Upload returns HTTP 200

---

## 🎯 **Expected Final State**

After running the sync script, you should have:

### User Accounts:
```
Auth-Service (authdb):
  - ID: 1
  - Username: demotest
  - Email: demotest@example.com
  - Password Hash: (bcrypt)

User-Service (userdb):
  - ID: 1
  - Username: demotest
  - Email: demotest@example.com
  - Name: Demo Test User
  - Active: true
```

### Service Status:
```
✓ postgres-auth    (healthy)
✓ postgres-user    (healthy)
✓ postgres-media   (healthy)
✓ auth-service     (healthy)
✓ user-service     (healthy)
✓ media-service    (healthy)
✓ feed-service     (healthy)
✓ messaging-service (healthy)
✓ api-gateway      (healthy)
```

### Functionality:
```
✓ Login works                 (HTTP 200)
✓ User validation works       (/users/1/exists → true)
✓ Content upload works        (HTTP 200)
✓ No 401 errors              (authentication fixed)
✓ No 403 errors              (user validation fixed)
```

---

## 🚀 **Quick Commands Reference**

### Full Sync (Recommended)
```bash
./scripts/sync-all-microservices.sh
```

### Check Sync Status
```bash
# Databases
docker exec postgres-auth psql -U postgres -lqt | grep -E "authdb|userdb|mediadb"
docker exec postgres-user psql -U postgres -lqt | grep -E "authdb|userdb|mediadb"
docker exec postgres-media psql -U postgres -lqt | grep -E "authdb|userdb|mediadb"

# Users
docker exec postgres-auth psql -U postgres -d authdb -c "SELECT COUNT(*) FROM app_users WHERE username='demotest';"
docker exec postgres-user psql -U postgres -d userdb -c "SELECT COUNT(*) FROM users WHERE username='demotest';"

# Services
docker ps --format "table {{.Names}}\t{{.Status}}"

# Authentication
curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"identifier":"demotest","password":"Demo@test1"}'

# User Validation
curl http://localhost:8081/users/1/exists
```

### Run Content-Generator
```bash
cd content-generator-testing
./mvnw spring-boot:run
```

---

## 📚 **Related Documentation**

- **`403_ERROR_FINAL_DIAGNOSIS.md`** - Detailed 403 error analysis
- **`PERMANENT_USER_SYNC_SOLUTION.md`** - Permanent sync solution
- **`AUTHENTICATION_TESTING_GUIDE.md`** - Auth testing guide
- **`scripts/sync-all-microservices.sh`** - This sync script

---

## ✅ **Success Criteria**

You'll know everything is synced when:

1. ✅ Script completes with "SYNCHRONIZATION COMPLETE - ALL SYSTEMS GO!"
2. ✅ Authentication test returns HTTP 200 with JWT token
3. ✅ User exists endpoint returns `true`
4. ✅ Content-generator uploads succeed (HTTP 200)
5. ✅ No 401 or 403 errors

---

**Last Updated:** December 3, 2025  
**Script Location:** `/home/srikanth-r/Desktop/social-media-backend/scripts/sync-all-microservices.sh`  
**Status:** ✅ Ready to use


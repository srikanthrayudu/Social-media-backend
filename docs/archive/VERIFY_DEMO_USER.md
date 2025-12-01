# How to Verify Demo User Was Created

## Quick Verification

Run this comprehensive script:

```bash
cd /home/srikanth-r/Desktop/social-media-backend
./scripts/verify-demo-user.sh
```

This script will check:
1. ✅ Docker is running
2. ✅ auth-service container is running
3. ✅ Demo user creation logs
4. ✅ Environment variables are correct
5. ✅ Demo user exists in database
6. ✅ Authentication endpoint works

## Manual Checks

### Check 1: Look in Auth Service Logs

```bash
docker logs auth-service | grep -i "demo user created"
```

**Expected:**
```
✓ Demo user created successfully:
  Username: demotest
  Email: demotest@example.com
  Password: Demo@test1
```

### Check 2: Query Database Directly

```bash
docker exec postgres-auth psql -U postgres -d authdb -c \
  "SELECT id, username, email, created_at FROM app_users WHERE username='demotest';"
```

**Expected:**
```
 id | username |         email          |         created_at
----+----------+------------------------+----------------------------
  1 | demotest | demotest@example.com   | 2025-12-03 12:00:00.000000
```

### Check 3: Test Authentication

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

**Expected (HTTP 200):**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": 1,
    "username": "demotest",
    "email": "demotest@example.com"
  }
}
```

## Results Interpretation

### ✅ Demo User EXISTS

If you see the user in database AND authentication returns HTTP 200:
- **Status:** Demo user was successfully created
- **Next Step:** Run content-generator (it should work now!)
  ```bash
  cd content-generator-testing
  ./mvnw spring-boot:run
  ```

### ❌ Demo User DOES NOT EXIST

If user not in database OR authentication returns HTTP 401:
- **Status:** Demo user was NOT created
- **This is why you're getting 401 errors!**

**Solutions:**

#### Solution 1: Restart auth-service
```bash
docker-compose restart auth-service
sleep 30
docker logs auth-service | grep -i "demo user created"
```

#### Solution 2: Check environment variables
```bash
docker exec auth-service env | grep AUTH_DEV
```

Should show:
```
AUTH_DEV_ENABLED=true
AUTH_DEV_USERNAME=demotest
AUTH_DEV_PASSWORD=Demo@test1
AUTH_DEV_EMAIL=demotest@example.com
```

If wrong, fix `docker-compose.yml` and restart.

#### Solution 3: Manually create user
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demotest",
    "email": "demotest@example.com",
    "password": "Demo@test1"
  }'
```

#### Solution 4: Reset database (nuclear option)
```bash
docker-compose down auth-service postgres-auth
docker volume rm social-media-backend_postgres-auth-data
docker-compose up -d
sleep 60
```

## Quick Reference

**Verification Script:**
```bash
./scripts/verify-demo-user.sh
```

**Expected Demo User:**
- Username: `demotest`
- Email: `demotest@example.com`
- Password: `Demo@test1`

**What Happens When It Works:**
1. Demo user exists in `app_users` table
2. Login returns HTTP 200 with JWT token
3. Content-generator can authenticate successfully
4. Video uploads work (no 401 errors)

**What Happens When It Doesn't Work:**
1. Demo user missing from database
2. Login returns HTTP 401
3. Content-generator can't authenticate
4. Video uploads fail with 401

---

**Run the verification script now to see the exact status of your demo user!**

```bash
cd /home/srikanth-r/Desktop/social-media-backend
./scripts/verify-demo-user.sh
```


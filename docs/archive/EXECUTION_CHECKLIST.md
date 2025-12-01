# Execution Checklist - Demo Credentials & Content Generator Testing

## 🎯 What to Run Now

Execute these commands in order:

---

## ✅ Option 1: Complete Automated Testing (Recommended)

### Single Command Execution
```bash
cd /home/srikanth-r/Desktop/social-media-backend
./scripts/startup-with-demo.sh
```

**This will automatically:**
- ✅ Start all Docker services
- ✅ Wait for services to initialize (90 seconds)
- ✅ Verify demo user creation
- ✅ Test authentication
- ✅ Validate JWT across all services
- ✅ Provide you with a JWT token

### Then Run Content Generator
```bash
./scripts/run-content-generator-via-gateway.sh
```

**This will:**
- ✅ Authenticate with demo credentials
- ✅ Upload 5 test videos
- ✅ Validate full end-to-end flow

---

## ✅ Option 2: Manual Step-by-Step

### Step 1: Start Services
```bash
cd /home/srikanth-r/Desktop/social-media-backend
docker-compose up -d
```

### Step 2: Wait for Initialization
```bash
# Wait 60 seconds for services to start
sleep 60
```

### Step 3: Verify Demo User Created
```bash
docker logs auth-service 2>&1 | grep -i "demo user created"
```

**Expected output:**
```
✓ Demo user created successfully:
  Username: demotest
  Email: demotest@example.com
  Password: Demo@test1
```

### Step 4: Test Authentication
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

**Expected output:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "...",
  "user": {
    "id": "...",
    "username": "demotest",
    "email": "demotest@example.com"
  }
}
```

### Step 5: Run Content Generator
```bash
cd content-generator-testing
./mvnw spring-boot:run
```

**Expected output:**
```
Content generator starting: count=5, concurrent=1, delay=500ms
Using API Gateway: http://localhost:8080
Authenticating with auth-service...
✓ Authentication successful
Generating 60s test video #1...
✓ Upload successful
Generating 60s test video #2...
✓ Upload successful
...
Content generator finished
```

---

## ✅ Option 3: Validation Only (If Services Already Running)

### Validate Demo Credentials
```bash
cd /home/srikanth-r/Desktop/social-media-backend
./scripts/validate-demo-credentials.sh
```

**This checks:**
- ✅ All services running
- ✅ Demo user exists
- ✅ Authentication works
- ✅ JWT validation across all services
- ✅ User synchronization
- ✅ JWT secret consistency

---

## 📊 Success Criteria

After running, you should see:

### ✅ Authentication Success
- HTTP 200 response from login
- Valid JWT token received
- Token contains user information

### ✅ Content Generator Success
- Authenticates successfully
- Generates 5 videos
- All uploads return HTTP 200
- No 401 or 403 errors

### ✅ Service Validation
- All Docker containers running
- Auth service: Demo user created
- User service: User synchronized
- Media service: Accepting uploads
- API Gateway: Routing correctly

---

## 🐛 Troubleshooting

### 🔴 If You Get 401 Unauthorized Error

**This is the most common issue!** Here's how to fix it:

#### Step 1: Run the Diagnostic Script
```bash
./scripts/diagnose-401-error.sh
```

This will tell you exactly what's wrong and how to fix it.

#### Step 2: Manual Diagnosis

**Check if services are running:**
```bash
docker ps | grep -E "auth-service|api-gateway"
```

**Expected:** Both containers should be listed and have status "Up" with "(healthy)"

**If services are NOT running:**
```bash
cd /home/srikanth-r/Desktop/social-media-backend
docker-compose up -d
sleep 60  # IMPORTANT: Wait for initialization!
```

**Check if demo user was created:**
```bash
docker logs auth-service 2>&1 | grep -i "demo user created"
```

**Expected output:**
```
✓ Demo user created successfully:
  Username: demotest
  Email: demotest@example.com
  Password: Demo@test1
```

**If demo user NOT found:**
```bash
# Check environment variables
docker exec auth-service env | grep AUTH_DEV

# Should show:
# AUTH_DEV_ENABLED=true
# AUTH_DEV_USERNAME=demotest
# AUTH_DEV_PASSWORD=Demo@test1
# AUTH_DEV_EMAIL=demotest@example.com

# If variables are missing or wrong, restart:
docker-compose restart auth-service
sleep 20
docker logs auth-service | grep -i demo
```

**Test authentication manually:**
```bash
curl -v -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

**Expected:** HTTP 200 with JWT token in response body

**If still 401:**
```bash
# Nuclear option: Reset auth database and recreate
docker-compose down auth-service postgres-auth
docker volume rm social-media-backend_postgres-auth-data
docker-compose up -d
sleep 60  # Wait for full initialization
docker logs auth-service | grep -i "demo user created"
```

### If Upload Fails (403)

```bash
# Check JWT secrets match
docker exec auth-service env | grep AUTH_JWT_SECRET
docker exec media-service env | grep AUTH_JWT_SECRET
docker exec api-gateway env | grep JWT_SECRET

# They should all be identical!
```

### If Services Won't Start

```bash
# Stop all services
docker-compose down

# Start fresh
docker-compose up -d

# Wait longer
sleep 90
```

---

## 📝 Quick Reference

**Demo Credentials:**
```
Username: demotest
Email:    demotest@example.com
Password: Demo@test1
```

**Key Endpoints:**
- Login: `POST http://localhost:8080/api/auth/login`
- Upload: `POST http://localhost:8080/api/media/reels`
- Profile: `GET http://localhost:8080/api/users/profile`

**Important Scripts:**
- `./scripts/startup-with-demo.sh` - Complete startup
- `./scripts/validate-demo-credentials.sh` - Validation
- `./scripts/run-content-generator-via-gateway.sh` - Content testing

---

## 🎯 Recommended Execution Path

**For first-time setup or after changes:**

```bash
# 1. Complete startup with validation
./scripts/startup-with-demo.sh

# 2. Run content generator
./scripts/run-content-generator-via-gateway.sh
```

**For daily development:**

```bash
# 1. Start services
docker-compose up -d && sleep 60

# 2. Validate
./scripts/validate-demo-credentials.sh

# 3. Test
./scripts/run-content-generator-via-gateway.sh
```

---

## ✨ Summary

You have everything configured! Just run:

```bash
cd /home/srikanth-r/Desktop/social-media-backend
./scripts/startup-with-demo.sh
```

Then run:

```bash
./scripts/run-content-generator-via-gateway.sh
```

**That's it!** The demo credentials are automatically created and work across all services. 🎉

---

**Last Updated:** December 3, 2025  
**Status:** Ready to Execute


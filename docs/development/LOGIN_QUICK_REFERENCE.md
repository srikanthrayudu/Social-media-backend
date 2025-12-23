# API Gateway Login - Quick Reference Guide

Quick commands for testing login functionality through the API Gateway.

---

## 🚀 Quick Start

### 1. Start Services
```bash
./start-system-podman.sh
```

### 2. Run Complete Test Suite
```bash
./test-login-via-gateway.sh
```

---

## 📝 Manual Testing

### Register New User
```bash
curl -X POST http://localhost:8080/api/v1/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test@123",
    "email": "testuser@example.com"
  }'
```

**Expected Response (201 Created):**
```json
{
  "id": 2,
  "username": "testuser",
  "email": "testuser@example.com"
}
```

---

### Login and Get JWT Token
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "testuser",
    "password": "Test@123"
  }'
```

**Expected Response (200 OK):**
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "userId": 2
}
```

---

### Store Token for Reuse
```bash
# Extract token and save to variable
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "testuser",
    "password": "Test@123"
  }' | jq -r '.token')

echo "Saved token: $TOKEN"
```

---

### Get Current User Info
```bash
curl -X GET http://localhost:8080/api/v1/auth/me \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json"
```

**Expected Response (200 OK):**
```json
{
  "id": 2,
  "username": "testuser",
  "email": "testuser@example.com"
}
```

---

## 🔐 Test Different Scenarios

### Test Login with Email
```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "testuser@example.com",
    "password": "Test@123"
  }'
```

### Test Invalid Credentials
```bash
curl -v -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "identifier": "testuser",
    "password": "wrongpassword"
  }'
```
**Expected: 401 Unauthorized**

### Test Missing Token
```bash
curl -v -X GET http://localhost:8080/api/v1/auth/me \
  -H "Content-Type: application/json"
```
**Expected: 401 Unauthorized**

### Test Invalid Token
```bash
curl -v -X GET http://localhost:8080/api/v1/auth/me \
  -H "Authorization: Bearer invalid.token.here" \
  -H "Content-Type: application/json"
```
**Expected: 401 Unauthorized**

---

## 🎯 Complete Login Flow (One-Liner)

```bash
# Login, extract token, and use it to get user info
curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | jq -r '.token' \
  | xargs -I {} curl -s -X GET http://localhost:8080/api/v1/auth/me \
      -H "Authorization: Bearer {}" \
      -H "Content-Type: application/json" \
  | jq '.'
```

---

## 🛠️ Debugging Commands

### Check Service Health
```bash
# API Gateway
curl http://localhost:8080/actuator/health

# Auth Service
curl http://localhost:8084/actuator/health
```

### View Service Logs
```bash
# API Gateway logs
podman logs api-gateway --tail 50 -f

# Auth Service logs
podman logs auth-service --tail 50 -f
```

### Check Running Containers
```bash
podman ps --format "table {{.Names}}\t{{.Status}}\t{{.Ports}}"
```

### Restart Services
```bash
# Restart specific service
podman restart auth-service
podman restart api-gateway

# Restart all services
podman compose -f podman-compose.yml restart
```

---

## 📊 API Endpoints Summary

### Public Endpoints (No Auth Required)
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/v1/auth/register` | POST | Register new user |
| `/api/v1/auth/login` | POST | Login and get JWT token |
| `/api/v1/auth/forgot-password` | POST | Request password reset |
| `/api/v1/auth/reset-password` | POST | Reset password with token |
| `/api/v1/auth/verify-email` | GET | Verify email address |

### Protected Endpoints (Requires JWT)
| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/v1/auth/me` | GET | Get current user info |
| `/api/v1/users/me` | GET | Get detailed user profile |
| `/api/v1/users/{id}` | GET | Get user by ID |
| `/api/v1/feed` | GET | Get user feed |
| `/api/v1/media` | GET/POST | Media operations |

---

## 🔍 Token Analysis

### Decode JWT Token (Without Verification)
```bash
# Requires jq
echo "eyJhbGci..." | cut -d'.' -f2 | base64 -d 2>/dev/null | jq '.'
```

### Example Token Payload
```json
{
  "sub": "testuser",
  "iat": 1766477013,
  "exp": 1766484213,
  "uid": 2
}
```

**Fields:**
- `sub`: Username
- `iat`: Issued at (Unix timestamp)
- `exp`: Expires at (Unix timestamp)
- `uid`: User ID

---

## 🔐 Password Requirements

- Minimum 8 characters
- At least one uppercase letter
- At least one lowercase letter
- At least one number
- At least one special character (@, $, !, %, *, ?, &)

**Valid Examples:**
- `Test@123`
- `Demo@test1`
- `MyPass123!`

---

## 📝 Environment Variables

### For Test Script
```bash
# Custom API Gateway URL
API_GATEWAY_URL=http://localhost:8080 ./test-login-via-gateway.sh

# Custom credentials
DEMO_USERNAME=myuser \
DEMO_PASSWORD=mypass \
DEMO_EMAIL=myuser@example.com \
./test-login-via-gateway.sh
```

---

## 🚨 Common Issues

### Issue: Connection Refused
**Solution:** Start services
```bash
./start-system-podman.sh
```

### Issue: 401 Unauthorized
**Solution:** Check if token is valid and not expired
```bash
# Get a fresh token
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | jq -r '.token')
```

### Issue: 500 Internal Server Error
**Solution:** Check service logs
```bash
podman logs auth-service --tail 100
podman logs api-gateway --tail 100
```

### Issue: Services Not Running
**Solution:** Check container status
```bash
podman ps -a
podman compose -f podman-compose.yml up -d
```

---

## 📚 Additional Resources

- **Full Test Results:** `LOGIN_TEST_RESULTS.md`
- **Test Script:** `test-login-via-gateway.sh`
- **API Gateway Config:** `api-gateway/src/main/resources/application.yml`
- **Auth Service Code:** `auth-service/src/main/java/com/pm/authservice/`

---

## 💡 Tips

1. **Use jq** for JSON formatting: `curl ... | jq '.'`
2. **Save tokens** to variables for easy reuse
3. **Check logs** when debugging issues
4. **Use the test script** for automated testing
5. **Monitor health endpoints** before testing

---

**Last Updated:** December 23, 2025  
**Status:** ✅ All tests passing


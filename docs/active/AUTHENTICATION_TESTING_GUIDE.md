# Authentication Testing Guide for Demo Credentials

## Quick Test Commands

### Test 1: Check if Demo User Exists in Database

```bash
docker exec postgres-auth psql -U postgres -d authdb -c \
  "SELECT id, username, email, created_at FROM app_users WHERE username='demotest';"
```

**Expected Output:**
```
 id | username |         email          |         created_at
----+----------+------------------------+----------------------------
  1 | demotest | demotest@example.com   | 2025-12-03 ...
(1 row)
```

---

### Test 2: Test Login Authentication

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

**Expected Output (HTTP 200):**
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

---

### Test 3: Get JWT Token Only

```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4
```

**Save token to variable:**
```bash
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4)

echo "JWT Token: $TOKEN"
```

---

### Test 4: Test JWT Token with Protected Endpoints

```bash
# Get token first
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4)

# Test User Service
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/users/profile

# Test Media Service
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/media/reels

# Test Feed Service
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/feed?page=0&size=10"
```

---

### Test 5: Test Invalid Credentials (Should Fail)

```bash
# Wrong password - should return 401
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"WrongPassword"}'
```

**Expected Output (HTTP 401):**
```json
{
  "error": "Unauthorized",
  "message": "Invalid credentials"
}
```

---

## Automated Test Scripts

### Script 1: Comprehensive Test
```bash
./scripts/test-demo-authentication.sh
```

### Script 2: Simple Test
```bash
./scripts/simple-auth-test.sh
```

### Script 3: Verify Demo User
```bash
./scripts/verify-demo-user.sh
```

---

## Manual Testing Steps

### Step 1: Ensure Services Are Running

```bash
docker ps | grep -E "auth-service|api-gateway"
```

Should show both containers running.

### Step 2: Check Demo User in Database

```bash
docker exec postgres-auth psql -U postgres -d authdb -c \
  "SELECT username, email FROM app_users WHERE username='demotest';"
```

### Step 3: Test Login

```bash
curl -v -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

Look for:
- `HTTP/1.1 200 OK` or `< HTTP/1.1 200`
- Response body containing `"token":`

### Step 4: Extract and Save Token

```bash
curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}' \
  | grep -o '"token":"[^"]*' | cut -d'"' -f4 | tee /tmp/demo-jwt-token.txt

echo "Token saved to /tmp/demo-jwt-token.txt"
```

### Step 5: Use Token for API Calls

```bash
# Load token
TOKEN=$(cat /tmp/demo-jwt-token.txt)

# Make authenticated request
curl -H "Authorization: Bearer $TOKEN" \
  http://localhost:8080/api/users/profile
```

---

## Testing with Postman/API Client

### Collection Setup

**Base URL:** `http://localhost:8080`

**Environment Variables:**
- `baseUrl`: `http://localhost:8080`
- `username`: `demotest`
- `password`: `Demo@test1`
- `token`: (will be set after login)

### Request 1: Login

```
POST {{baseUrl}}/api/auth/login
Content-Type: application/json

{
  "identifier": "{{username}}",
  "password": "{{password}}"
}
```

**Tests (Postman):**
```javascript
pm.test("Login successful", function () {
    pm.response.to.have.status(200);
});

pm.test("Token received", function () {
    var jsonData = pm.response.json();
    pm.expect(jsonData.token).to.exist;
    pm.environment.set("token", jsonData.token);
});
```

### Request 2: Get User Profile

```
GET {{baseUrl}}/api/users/profile
Authorization: Bearer {{token}}
```

### Request 3: Get Media Reels

```
GET {{baseUrl}}/api/media/reels
Authorization: Bearer {{token}}
```

---

## Troubleshooting

### Issue: 401 Unauthorized

**Check 1: User exists?**
```bash
docker exec postgres-auth psql -U postgres -d authdb -c \
  "SELECT * FROM app_users WHERE username='demotest';"
```

**Check 2: Services running?**
```bash
docker ps | grep -E "auth|gateway"
```

**Check 3: Logs**
```bash
docker logs auth-service | tail -50
docker logs api-gateway | tail -50
```

### Issue: Connection Timeout

**Check 1: API Gateway responding?**
```bash
curl http://localhost:8080/actuator/health
```

**Check 2: Wait longer**
```bash
# Services may still be starting
sleep 30
```

### Issue: Empty Response

**Solution:** Add verbose flag to see what's happening
```bash
curl -v -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"identifier":"demotest","password":"Demo@test1"}'
```

---

## Expected Results Summary

✅ **Successful Authentication:**
- HTTP 200 OK
- JSON response with `token`, `refreshToken`, and `user` object
- Token can be used for subsequent API calls
- Protected endpoints return 200 with token, 401 without

❌ **Failed Authentication:**
- HTTP 401 Unauthorized
- Error message in response
- Usually means: wrong credentials OR user doesn't exist

---

## Demo Credentials Reference

```
Username: demotest
Email:    demotest@example.com
Password: Demo@test1
```

These credentials are:
- ✅ Created automatically on auth-service startup (if fix applied)
- ✅ Meet all password policy requirements
- ✅ Configured in docker-compose.yml
- ✅ Work across all services via JWT token

---

**Last Updated:** December 3, 2025  
**Status:** Ready for Testing


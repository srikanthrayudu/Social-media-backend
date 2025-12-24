# Authentication Testing Guide - Through API Gateway

This guide provides comprehensive authentication testing through the API Gateway.

## Prerequisites

Ensure all services are running:
```bash
./run-local-complete.sh start
```

Wait for all services to be healthy (check logs):
```bash
tail -f logs/local/api-gateway.log
tail -f logs/local/auth-service.log
```

## Quick Test

Run the automated quick test:
```bash
./quick-auth-test.sh
```

## Comprehensive Test

Run the full authentication test suite:
```bash
./test-auth-gateway.sh
```

## Manual Testing Steps

### 1. Check Service Health

**API Gateway:**
```bash
curl http://localhost:8080/actuator/health
```

**Expected Response:**
```json
{
  "status": "UP"
}
```

**Auth Service (Direct):**
```bash
curl http://localhost:8084/actuator/health
```

### 2. User Registration

**Endpoint:** `POST /api/auth/register`

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "email": "test@example.com",
    "password": "Test@123456"
  }'
```

**Expected Response (201 Created):**
```json
{
  "userId": "123e4567-e89b-12d3-a456-426614174000",
  "username": "testuser",
  "email": "test@example.com",
  "message": "User registered successfully"
}
```

**Validation:**
- Username: 3-50 characters, alphanumeric
- Email: Valid email format
- Password: Min 8 chars, uppercase, lowercase, digit, special char

### 3. User Login

**Endpoint:** `POST /api/auth/login`

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser",
    "password": "Test@123456"
  }'
```

**Expected Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400,
  "userId": "123e4567-e89b-12d3-a456-426614174000",
  "username": "testuser"
}
```

**Save the tokens for subsequent requests!**

### 4. Access Protected Endpoint

**Endpoint:** `GET /api/users/me`

**Request:**
```bash
curl http://localhost:8080/api/users/me \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

**Expected Response (200 OK):**
```json
{
  "id": "123e4567-e89b-12d3-a456-426614174000",
  "username": "testuser",
  "email": "test@example.com",
  "createdAt": "2025-12-25T10:00:00Z"
}
```

### 5. Test Invalid Token

**Request:**
```bash
curl http://localhost:8080/api/users/me \
  -H "Authorization: Bearer invalid_token"
```

**Expected Response (401 Unauthorized):**
```json
{
  "error": "Unauthorized",
  "message": "Invalid or expired token"
}
```

### 6. Test No Token

**Request:**
```bash
curl http://localhost:8080/api/users/me
```

**Expected Response (401 Unauthorized):**
```json
{
  "error": "Unauthorized",
  "message": "No authorization token provided"
}
```

### 7. Refresh Access Token

**Endpoint:** `POST /api/auth/refresh`

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Content-Type: application/json" \
  -d '{
    "refreshToken": "YOUR_REFRESH_TOKEN"
  }'
```

**Expected Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400
}
```

### 8. Logout

**Endpoint:** `POST /api/auth/logout`

**Request:**
```bash
curl -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

**Expected Response (200 OK or 204 No Content):**
```json
{
  "message": "Logged out successfully"
}
```

## Complete Test Flow

Here's a complete test flow with actual values:

```bash
#!/bin/bash

# 1. Register
REGISTER_RESP=$(curl -s -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser123",
    "email": "test123@example.com",
    "password": "Test@123456"
  }')

echo "Registration Response:"
echo $REGISTER_RESP | jq .

# 2. Login
LOGIN_RESP=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "testuser123",
    "password": "Test@123456"
  }')

echo "Login Response:"
echo $LOGIN_RESP | jq .

# Extract token
TOKEN=$(echo $LOGIN_RESP | jq -r '.accessToken')
echo "Access Token: $TOKEN"

# 3. Access protected endpoint
PROFILE_RESP=$(curl -s http://localhost:8080/api/users/me \
  -H "Authorization: Bearer $TOKEN")

echo "Profile Response:"
echo $PROFILE_RESP | jq .

# 4. Test invalid token
INVALID_RESP=$(curl -s http://localhost:8080/api/users/me \
  -H "Authorization: Bearer invalid_token")

echo "Invalid Token Response:"
echo $INVALID_RESP | jq .

# 5. Logout
LOGOUT_RESP=$(curl -s -X POST http://localhost:8080/api/auth/logout \
  -H "Authorization: Bearer $TOKEN")

echo "Logout Response:"
echo $LOGOUT_RESP | jq .
```

## Testing Scenarios

### Scenario 1: Successful Registration and Login
1. Register new user → 201 Created
2. Login with credentials → 200 OK, receive tokens
3. Access protected endpoint → 200 OK
4. Logout → 200 OK

### Scenario 2: Duplicate Registration
1. Register user → 201 Created
2. Register same user again → 400 Bad Request or 409 Conflict

### Scenario 3: Invalid Login
1. Login with wrong password → 401 Unauthorized
2. Login with non-existent user → 401 Unauthorized

### Scenario 4: Token Expiration
1. Login → Get token
2. Wait for token to expire (24 hours by default)
3. Access protected endpoint → 401 Unauthorized
4. Use refresh token → Get new access token

### Scenario 5: Security Tests
1. Access endpoint without token → 401 Unauthorized
2. Access endpoint with malformed token → 401 Unauthorized
3. Access endpoint with expired token → 401 Unauthorized
4. Use token after logout → 401 Unauthorized

## API Gateway Routes

The API Gateway routes authentication requests to the auth-service:

| Endpoint | Method | Target | Description |
|----------|--------|--------|-------------|
| `/api/auth/register` | POST | auth-service:8084 | User registration |
| `/api/auth/login` | POST | auth-service:8084 | User login |
| `/api/auth/refresh` | POST | auth-service:8084 | Refresh token |
| `/api/auth/logout` | POST | auth-service:8084 | Logout |
| `/api/users/*` | ALL | user-service:8081 | User endpoints (protected) |

## JWT Token Details

### Access Token
- **Type:** JWT (JSON Web Token)
- **Algorithm:** HS256 (HMAC-SHA256)
- **Expiration:** 24 hours (configurable)
- **Claims:**
  - `sub`: User ID
  - `username`: Username
  - `iat`: Issued at
  - `exp`: Expiration time

### Refresh Token
- **Type:** JWT
- **Expiration:** 30 days (configurable)
- **Purpose:** Obtain new access token without re-login

## Troubleshooting

### Services Not Responding

**Check if services are running:**
```bash
./run-local-complete.sh status
```

**Check logs:**
```bash
tail -f logs/local/api-gateway.log
tail -f logs/local/auth-service.log
```

**Restart services:**
```bash
./run-local-complete.sh stop-services
./run-local-complete.sh services
```

### Token Issues

**Invalid token format:**
- Ensure `Authorization: Bearer ` prefix
- Token should be complete JWT string

**Token expired:**
- Use refresh token to get new access token
- Or login again

**Token rejected:**
- Check JWT_SECRET is consistent across services
- Verify token is not tampered with

### Database Issues

**Check PostgreSQL:**
```bash
psql -U postgres -d authdb -c "SELECT * FROM users LIMIT 5;"
```

**Reset database:**
```bash
psql -U postgres -d authdb -c "TRUNCATE users CASCADE;"
```

## Security Best Practices

1. **Never log tokens** - Keep tokens secure
2. **Use HTTPS** - In production, always use HTTPS
3. **Short-lived tokens** - Keep access token expiration short
4. **Secure refresh tokens** - Store refresh tokens securely
5. **Logout properly** - Always logout and invalidate tokens

## Performance Testing

### Load Test Registration
```bash
for i in {1..100}; do
  curl -X POST http://localhost:8080/api/auth/register \
    -H "Content-Type: application/json" \
    -d "{\"username\":\"user$i\",\"email\":\"user$i@example.com\",\"password\":\"Test@123456\"}" &
done
wait
```

### Load Test Login
```bash
for i in {1..100}; do
  curl -X POST http://localhost:8080/api/auth/login \
    -H "Content-Type: application/json" \
    -d "{\"username\":\"user$i\",\"password\":\"Test@123456\"}" &
done
wait
```

## Next Steps

After authentication testing:

1. **Test User Service** - Profile management
2. **Test Media Service** - File uploads with auth
3. **Test Feed Service** - Authenticated feed access
4. **Test API Gateway routing** - All service integrations

## Automated Testing

Run the provided test scripts:

```bash
# Quick test (30 seconds)
./quick-auth-test.sh

# Comprehensive test (2 minutes)
./test-auth-gateway.sh
```

Both scripts automatically:
- Check service health
- Register test user
- Login and get tokens
- Test protected endpoints
- Validate security
- Cleanup test data

Happy Testing! 🚀


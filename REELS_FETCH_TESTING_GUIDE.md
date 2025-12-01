# Reels Fetch Testing Guide

## Testing Flow: API Gateway → Feed Service with Demo Credentials

This document explains how to test fetching reels through the API Gateway to the Feed Service using demo credentials.

---

## Prerequisites

1. **Services Running**: Ensure all services are up and running
   ```bash
   podman ps --format "{{.Names}}" | grep -E "api-gateway|feed-service|auth-service"
   ```

2. **Demo User Configured**: The demo user should be auto-created on startup
   - Username: `demotest`
   - Email: `demotest@example.com`
   - Password: `Demo@test1`

---

## Test Scripts Available

### 1. Python Test Script (Recommended)
```bash
python3 test-reels-api.py
```

### 2. Bash Test Script
```bash
./test-reels-fetch.sh
```

---

## Manual Testing Steps

### Step 1: Verify Services Are Running

Check service health:
```bash
# API Gateway
curl http://localhost:8080/actuator/health | jq .

# Auth Service  
curl http://localhost:8084/actuator/health | jq .

# Feed Service
curl http://localhost:8083/actuator/health | jq .
```

Expected response: `{"status":"UP",...}`

---

### Step 2: Login with Demo Credentials

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "demotest",
    "password": "Demo@test1"
  }'
```

**Expected Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "userId": 1,
  "username": "demotest",
  "email": "demotest@example.com"
}
```

**Save the token and userId** for next steps.

---

### Step 3: Fetch Reels Through API Gateway

Replace `<TOKEN>` and `<USER_ID>` with values from Step 2:

```bash
curl -X GET "http://localhost:8080/api/v1/feed?userId=<USER_ID>&count=10" \
  -H "Authorization: Bearer <TOKEN>" \
  -H "Accept: application/json"
```

**Example:**
```bash
TOKEN="eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
USER_ID=1

curl -X GET "http://localhost:8080/api/v1/feed?userId=${USER_ID}&count=10" \
  -H "Authorization: Bearer ${TOKEN}" \
  -H "Accept: application/json" | jq .
```

---

### Step 4: Test Direct Feed Service Access (Optional)

Test without going through API Gateway:

```bash
curl -X GET "http://localhost:8083/v1/feed?userId=${USER_ID}&count=10" \
  -H "Accept: application/json" | jq .
```

---

## Expected Responses

### Success (200 OK)
```json
[
  {
    "reelId": "12345",
    "userId": 2,
    "title": "Amazing sunset",
    "description": "Beautiful sunset at the beach",
    "videoUrl": "http://localhost:9000/media/videos/12345.mp4",
    "thumbnailUrl": "http://localhost:9000/media/thumbnails/12345.jpg",
    "duration": 30,
    "views": 1000,
    "likes": 150,
    "createdAt": "2025-12-20T10:30:00Z"
  },
  ...
]
```

### No Reels Found (Empty Array)
```json
[]
```

This means the system is working, but no reels exist in the database yet.

### Authentication Error (401/403)
```json
{
  "error": "Unauthorized",
  "message": "Invalid or expired token"
}
```

**Solution**: Re-login to get a fresh token.

### Routing Error (404)
```json
{
  "error": "Not Found",
  "message": "No endpoint found for /api/v1/feed"
}
```

**Solution**: Check API Gateway routing configuration.

---

## Troubleshooting

### Issue 1: No Reels in Database

**Check if reels exist:**
```bash
podman exec postgres-media psql -U postgres -d mediadb -c \
  "SELECT COUNT(*) FROM media WHERE media_type = 'VIDEO';"
```

**Populate with test data:**
```bash
cd content-generator-testing
./run-200-reels.sh
```

---

### Issue 2: Demo User Not Found

**Check if demo user was created:**
```bash
podman logs auth-service 2>&1 | grep -i "demo user"
```

**Expected output:**
```
Demo user created successfully
  Username: demotest
  Email: demotest@example.com
  Password: Demo@test1
```

**If not found**, restart auth-service:
```bash
podman restart auth-service
```

---

### Issue 3: Token Expired

Tokens expire after a certain time. If you get 401/403 errors:

1. Login again to get a fresh token
2. Use the new token in subsequent requests

---

### Issue 4: Feed Service Not Responding

**Check Feed Service logs:**
```bash
podman logs feed-service 2>&1 | tail -50
```

**Check if Feed Service is registered with Eureka:**
```bash
curl http://localhost:8761/eureka/apps/FEED-SERVICE | grep -i "status"
```

Expected: `<status>UP</status>`

---

## Using Postman

Import the Postman collection and use the "Feed Service" folder:

1. **Import Collection**: `/postman/Social-Media-Backend-API.postman_collection.json`
2. **Set Environment Variables**:
   - `baseUrl`: `http://localhost:8080`
   - `token`: (obtained from login)
   - `userId`: (obtained from login)
3. **Run Request**: "Get User Feed" under Feed Service folder

---

## Verification Checklist

- [ ] API Gateway health check returns 200 OK
- [ ] Auth Service health check returns 200 OK  
- [ ] Feed Service health check returns 200 OK
- [ ] Login with demo credentials succeeds
- [ ] Token and userId are returned in login response
- [ ] Feed request returns 200 OK (or empty array if no reels)
- [ ] No 403/401 errors (authentication working)
- [ ] No 404 errors (routing working)
- [ ] Reels data is properly formatted JSON

---

## Alternative: Using httpie

If `curl` is causing issues, try `httpie`:

```bash
# Install httpie
sudo apt install httpie  # or: pip install httpie

# Login
http POST localhost:8080/api/auth/login username=demotest password=Demo@test1

# Fetch reels
http GET localhost:8080/api/v1/feed userId==1 count==10 \
  "Authorization:Bearer <TOKEN>"
```

---

## Complete Example Script

Save this as `quick-test-reels.sh`:

```bash
#!/bin/bash

echo "1. Logging in..."
RESPONSE=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demotest","password":"Demo@test1"}')

TOKEN=$(echo $RESPONSE | jq -r '.token')
USER_ID=$(echo $RESPONSE | jq -r '.userId')

echo "   Token: ${TOKEN:0:30}..."
echo "   User ID: $USER_ID"

echo ""
echo "2. Fetching reels..."
curl -X GET "http://localhost:8080/api/v1/feed?userId=${USER_ID}&count=10" \
  -H "Authorization: Bearer ${TOKEN}" \
  -H "Accept: application/json" | jq .

echo ""
echo "Done!"
```

Run it:
```bash
chmod +x quick-test-reels.sh
./quick-test-reels.sh
```

---

## Next Steps

After successful testing:

1. **Populate More Reels**: Use content generator to create test data
2. **Test Interactions**: Record likes, views, shares
3. **Test Recommendations**: Check personalized feed
4. **Frontend Integration**: Connect React app to fetch and display reels

---

## Related Documentation

- [Frontend Integration Guide](FRONTEND_INTEGRATION_GUIDE.md)
- [API v1 Guide](API_V1_ONLY_GUIDE.md)
- [Database Credentials](DATABASE_CREDENTIALS.md)
- [No 403 Errors Guide](NO_403_ERRORS_GUIDE.md)

---

**Last Updated**: December 20, 2025
**Status**: Ready for Testing


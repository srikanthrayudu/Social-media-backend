# Reels Fetch Testing - Complete Setup

## Summary

I've created comprehensive test scripts and documentation to help you test fetching reels through the API Gateway to the Feed Service using demo credentials.

---

## Files Created

### 1. **test-reels-fetch.sh** (Comprehensive Bash Script)
   - Full-featured test with health checks
   - Tests both API Gateway and direct Feed Service access
   - Checks database for existing reels
   - Color-coded output
   - Error handling and troubleshooting tips

### 2. **test-reels-api.py** (Python Script - Recommended)
   - Python-based testing using `requests` library  
   - Better error handling
   - JSON parsing and formatting
   - Saves responses to files
   - More reliable than bash version

### 3. **quick-test-reels.sh** (Simple Quick Test)
   - Minimal dependencies
   - Fast execution
   - Creates response files for inspection
   - Best for quick validation

### 4. **REELS_FETCH_TESTING_GUIDE.md** (Comprehensive Documentation)
   - Step-by-step manual testing instructions
   - Troubleshooting guide
   - Expected responses
   - Alternative tools (httpie, Postman)
   - Complete examples

---

## Quick Start

### Option 1: Python Script (Recommended)
```bash
cd /home/srikanth-r/Desktop/social-media-backend
python3 test-reels-api.py
```

### Option 2: Quick Bash Script
```bash
cd /home/srikanth-r/Desktop/social-media-backend
./quick-test-reels.sh
```

### Option 3: Manual Testing
Follow the guide in `REELS_FETCH_TESTING_GUIDE.md`

---

## Test Flow

The scripts test the following flow:

```
1. Check Services Health
   ├─ API Gateway (localhost:8080)
   ├─ Auth Service (localhost:8084)
   └─ Feed Service (localhost:8083)

2. Login with Demo Credentials
   ├─ POST /api/auth/login
   ├─ Username: demotest
   ├─ Password: Demo@test1
   └─ Returns: { token, userId }

3. Fetch Reels via API Gateway
   ├─ GET /api/v1/feed?userId={userId}&count=10
   ├─ Header: Authorization: Bearer {token}
   └─ Returns: Array of reel objects

4. Test Direct Feed Service (Comparison)
   ├─ GET localhost:8083/v1/feed
   └─ Verify routing is working

5. Check Database for Reels
   └─ Query: SELECT COUNT(*) FROM media WHERE media_type = 'VIDEO'
```

---

## Demo Credentials

The following demo user should be auto-created when auth-service starts:

- **Username**: `demotest`
- **Email**: `demotest@example.com`  
- **Password**: `Demo@test1`
- **Auto-creation**: Enabled via `AUTH_DEV_ENABLED=true`

**Verify demo user creation:**
```bash
podman logs auth-service 2>&1 | grep -i "demo user"
```

---

## Expected Results

### Scenario 1: System Working, Reels Exist
```
✓ Services Health: OK
✓ Authentication: Successful
✓ API Gateway → Feed Service: Success (HTTP 200)
✓ Retrieved: 10+ reels
✓ Reels in Database: 50+ videos
```

### Scenario 2: System Working, No Reels Yet
```
✓ Services Health: OK
✓ Authentication: Successful
✓ API Gateway → Feed Service: Success (HTTP 200)
✓ Retrieved: 0 reels (empty array)
⚠ Reels in Database: 0 videos

Next Step: Populate database with test data
```

### Scenario 3: Authentication Issue
```
✓ Services Health: OK
✗ Authentication: Failed (HTTP 401/403)

Next Step: Check demo user creation
```

### Scenario 4: Routing Issue
```
✓ Services Health: OK
✓ Authentication: Successful
✗ API Gateway → Feed Service: Failed (HTTP 404)

Next Step: Check API Gateway routing configuration
```

---

## Troubleshooting

### If Login Fails

1. **Check if demo user was created:**
   ```bash
   podman logs auth-service 2>&1 | grep -i "demo"
   ```

2. **Check auth service database:**
   ```bash
   podman exec postgres-auth psql -U postgres -d authdb -c \
     "SELECT username, email, enabled FROM users WHERE username = 'demotest';"
   ```

3. **Restart auth service:**
   ```bash
   podman restart auth-service
   ```

### If No Reels Found

1. **Check media database:**
   ```bash
   podman exec postgres-media psql -U postgres -d mediadb -c \
     "SELECT media_id, title, media_type FROM media LIMIT 5;"
   ```

2. **Populate with test data:**
   ```bash
   cd content-generator-testing
   ./run-200-reels.sh
   ```

### If Routing Fails

1. **Check API Gateway routes:**
   ```bash
   curl http://localhost:8080/actuator/gateway/routes | jq .
   ```

2. **Check Eureka registration:**
   ```bash
   curl http://localhost:8761/eureka/apps/FEED-SERVICE
   ```

3. **Check API Gateway logs:**
   ```bash
   podman logs api-gateway 2>&1 | tail -50
   ```

---

## Manual cURL Commands

If scripts are having issues, use these manual commands:

### 1. Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demotest","password":"Demo@test1"}'
```

### 2. Fetch Reels (replace TOKEN and USER_ID)
```bash
curl -X GET "http://localhost:8080/api/v1/feed?userId=1&count=10" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Accept: application/json"
```

### 3. Pretty Print with jq
```bash
curl -X GET "http://localhost:8080/api/v1/feed?userId=1&count=10" \
  -H "Authorization: Bearer YOUR_TOKEN_HERE" \
  -H "Accept: application/json" | jq .
```

---

## Response Files

The test scripts create these files for inspection:

- **login-response.json**: Login API response with token and userId
- **reels-response.json**: Reels data from Feed Service
- Test logs and output

---

## Integration with Frontend

Once the API is tested and working, integrate with your React frontend:

### Example React Code:
```javascript
// Login
const login = async () => {
  const response = await fetch('http://localhost:8080/api/auth/login', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      username: 'demotest',
      password: 'Demo@test1'
    })
  });
  const data = await response.json();
  localStorage.setItem('token', data.token);
  localStorage.setItem('userId', data.userId);
};

// Fetch Reels
const fetchReels = async () => {
  const token = localStorage.getItem('token');
  const userId = localStorage.getItem('userId');
  
  const response = await fetch(
    `http://localhost:8080/api/v1/feed?userId=${userId}&count=10`,
    {
      headers: {
        'Authorization': `Bearer ${token}`,
        'Accept': 'application/json'
      }
    }
  );
  const reels = await response.json();
  return reels;
};
```

---

## Next Steps

1. ✅ **Run Test Script**: Execute one of the test scripts
2. ✅ **Verify Flow**: Confirm API Gateway → Feed Service works
3. ⬜ **Populate Data**: Add test reels if database is empty
4. ⬜ **Test Interactions**: Test likes, views, shares
5. ⬜ **Frontend Integration**: Connect React app
6. ⬜ **Performance Testing**: Test with larger datasets

---

## Support Documentation

Refer to these guides for more information:

- **REELS_FETCH_TESTING_GUIDE.md**: Detailed testing instructions
- **FRONTEND_INTEGRATION_GUIDE.md**: Frontend API integration
- **API_V1_ONLY_GUIDE.md**: API v1 endpoints reference
- **DATABASE_CREDENTIALS.md**: All service credentials
- **NO_403_ERRORS_GUIDE.md**: Authentication troubleshooting

---

## Quick Reference

| Service | Port | Health Check |
|---------|------|-------------|
| API Gateway | 8080 | http://localhost:8080/actuator/health |
| Auth Service | 8084 | http://localhost:8084/actuator/health |
| Feed Service | 8083 | http://localhost:8083/actuator/health |
| User Service | 8081 | http://localhost:8081/actuator/health |
| Media Service | 8082 | http://localhost:8082/actuator/health |

| Endpoint | Method | Purpose |
|----------|--------|---------|
| /api/v1/auth/login | POST | Authenticate user |
| /api/v1/feed | GET | Fetch personalized feed |
| /api/v1/feed/recommend | GET | Get recommendations |
| /api/v1/media/reels | POST | Upload new reel |

---

**Created**: December 20, 2025  
**Status**: Ready for Testing  
**Version**: 1.0

---

## Summary

You now have everything you need to test fetching reels:

1. ✅ **3 test scripts** (Python, comprehensive bash, quick bash)
2. ✅ **Comprehensive documentation** with troubleshooting
3. ✅ **Demo credentials** configured and ready
4. ✅ **Manual testing commands** for direct testing
5. ✅ **Frontend integration examples** for next phase

**Start testing with:** `python3 test-reels-api.py` or `./quick-test-reels.sh`


# Feed Service Reels Testing Guide

## 🎯 Quick Start

Run the comprehensive test suite to fetch and test reels from the feed service:

```bash
./test-feed-reels-comprehensive.sh
```

---

## 📋 What It Tests

The script performs **10 comprehensive tests**:

### 1. **Service Health Checks** ✅
- Verifies API Gateway is running
- Verifies Feed Service is running
- Checks `/actuator/health` endpoints

### 2. **User Authentication** ✅
- Logs in with demo credentials
- Obtains JWT token
- Extracts user ID

### 3. **Fetch Personalized Feed** ✅ **[MAIN TEST]**
- Endpoint: `GET /api/v1/feed?userId={userId}&count=20`
- Fetches personalized reels
- Measures response time
- Saves response to file

### 4. **Validate Reel Structure** ✅
- Checks required fields: id, title, creatorId, creatorUsername
- Validates data types
- Displays sample reel information

### 5. **Fetch by Category** ✅
- Endpoint: `GET /api/v1/feed/category/Music`
- Tests category filtering
- Verifies pagination

### 6. **Fetch Trending Reels** ✅
- Endpoint: `GET /api/v1/feed/trending`
- Gets popular reels
- Tests trending algorithm

### 7. **Search Reels** ✅
- Endpoint: `GET /api/v1/feed/search?query=test`
- Tests search functionality
- Validates search results

### 8. **Performance Test** ✅
- Makes 5 consecutive requests
- Measures response times
- Calculates average latency
- Flags if >2 seconds

### 9. **Direct Feed Service Access** ✅
- Tests direct access (without gateway)
- Verifies service independence

### 10. **Error Handling** ✅
- Tests invalid token rejection
- Verifies proper 401/403 responses

---

## 📊 Expected Output

```
╔══════════════════════════════════════════════════════════════════╗
║                                                                  ║
║      Feed Service Reels Testing - Complete Test Suite           ║
║                                                                  ║
╚══════════════════════════════════════════════════════════════════╝

[TEST 1] Service Health Checks
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  Checking API Gateway... UP
  Checking Feed Service... UP
  ✓ PASSED

[TEST 2] User Authentication
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  Username: demotest
  User ID: 1
  Token: eyJhbGciOiJIUzI1NiIsInR5cCI6...
  ✓ PASSED

[TEST 3] Fetch Personalized Feed/Reels
━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
  Endpoint: GET /api/v1/feed
  Count: 20 reels
  Response Time: 234ms
  Reels Fetched: 20
  Saved to: ./test-results/feed_response_20251221_143052.json
  ✓ PASSED

[... more tests ...]

╔══════════════════════════════════════════════════════════════════╗
║                      TEST SUMMARY                                ║
╚══════════════════════════════════════════════════════════════════╝

  Total Tests:  10
  Passed:       10
  Failed:       0

╔══════════════════════════════════════════════════════════════════╗
║                    ✓ ALL TESTS PASSED                           ║
╚══════════════════════════════════════════════════════════════════╝
```

---

## 📁 Output Files

Test results are saved to `./test-results/`:

- `feed_response_YYYYMMDD_HHMMSS.json` - Complete feed response with all reels

**Example response structure:**
```json
[
  {
    "id": 123,
    "title": "Amazing Music Video",
    "description": "Check out this awesome track!",
    "creatorId": 1,
    "creatorUsername": "demotest",
    "category": "Music",
    "videoUrl": "http://localhost:9000/media-files/reel-123.mp4",
    "thumbnailUrl": "http://localhost:9000/media-files/thumb-123.jpg",
    "viewCount": 1523,
    "likeCount": 234,
    "commentCount": 45,
    "shareCount": 12,
    "hashtags": ["music", "trending"],
    "createdAt": "2025-12-21T10:30:00"
  },
  ...
]
```

---

## 🔧 Configuration

### Environment Variables

Override defaults with environment variables:

```bash
# Custom API Gateway URL
export API_GATEWAY_URL="http://your-server:8080"

# Custom credentials
export DEMO_USERNAME="testuser"
export DEMO_PASSWORD="TestPass123"

# Run tests
./test-feed-reels-comprehensive.sh
```

### Default Configuration

```bash
API_GATEWAY_URL=http://localhost:8080
FEED_SERVICE_URL=http://localhost:8083
DEMO_USERNAME=demotest
DEMO_PASSWORD=Demo@test1
```

---

## 🚀 Prerequisites

### 1. Services Running

Ensure all services are up:

```bash
# Using podman-compose
podman-compose -f podman-compose.yml up -d

# Or using the startup script
./monitoring/start-monitoring.sh
```

### 2. Demo User Created

The demo user should be auto-created by auth-service:
- Username: `demotest`
- Password: `Demo@test1`

### 3. Reels Available

Ensure there are reels in the database. You can:

**Option A: Use content generator**
```bash
cd content-generator-testing
./mvnw spring-boot:run
```

**Option B: Upload manually via API**
```bash
# See FRONTEND_MEDIA_UPLOAD_GUIDE.md
```

---

## 🧪 Testing Specific Endpoints

### Test Only Personalized Feed

```bash
# Login
TOKEN=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demotest","password":"Demo@test1"}' \
  | jq -r '.token')

USER_ID=$(curl -s -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"demotest","password":"Demo@test1"}' \
  | jq -r '.userId')

# Fetch feed
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/feed?userId=${USER_ID}&count=10" \
  | jq '.'
```

### Test Category Feed

```bash
# Get Music category reels
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/feed/category/Music?page=0&size=10" \
  | jq '.'
```

### Test Trending Feed

```bash
# Get trending reels
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/feed/trending?page=0&size=10" \
  | jq '.'
```

### Test Search

```bash
# Search for reels
curl -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/feed/search?query=music&page=0&size=10" \
  | jq '.'
```

---

## 📊 Feed Service Endpoints

### Available Endpoints

| Endpoint | Method | Description | Auth Required |
|----------|--------|-------------|---------------|
| `/api/v1/feed` | GET | Personalized feed | Yes |
| `/api/v1/feed/category/{category}` | GET | Category-based feed | Yes |
| `/api/v1/feed/trending` | GET | Trending reels | Yes |
| `/api/v1/feed/search` | GET | Search reels | Yes |
| `/api/v1/feed/following` | GET | Following feed | Yes |
| `/api/v1/feed/{reelId}` | GET | Single reel details | Yes |

### Query Parameters

**Personalized Feed:**
- `userId` (required) - User ID for personalization
- `count` (optional, default=10) - Number of reels to fetch

**Category/Trending/Search:**
- `page` (optional, default=0) - Page number
- `size` (optional, default=10) - Items per page
- `query` (required for search) - Search query

---

## 🐛 Troubleshooting

### Services Not Running

**Error:** `Service Health Checks failed`

**Solution:**
```bash
# Check service status
podman ps

# Start services
podman-compose -f podman-compose.yml up -d

# Check logs
podman logs api-gateway
podman logs feed-service
```

### Authentication Failed

**Error:** `Login failed! HTTP 401`

**Solution:**
1. Verify demo user exists:
```bash
curl http://localhost:8084/actuator/health
```

2. Check auth-service logs:
```bash
podman logs auth-service | grep -i demo
```

3. Recreate demo user if needed (auth-service auto-creates on startup)

### No Reels Returned

**Error:** `No reels returned`

**Solution:**
1. Check if reels exist in database:
```bash
# Direct media service call
curl http://localhost:8082/api/v1/media/reels
```

2. Upload test reels:
```bash
cd content-generator-testing
./mvnw spring-boot:run -Dspring-boot.run.arguments="--contentgen.count=50"
```

### Slow Response Times

**Error:** `Average response time too high`

**Solution:**
1. Check service resources:
```bash
podman stats
```

2. Check database connections:
```bash
podman logs postgres-media | tail -50
```

3. Monitor with Grafana:
```bash
open http://localhost:3000
```

---

## 📈 Performance Benchmarks

### Expected Response Times

| Endpoint | Expected | Good | Acceptable |
|----------|----------|------|------------|
| Personalized Feed | <200ms | <500ms | <1000ms |
| Category Feed | <150ms | <400ms | <800ms |
| Trending | <100ms | <300ms | <600ms |
| Search | <300ms | <600ms | <1200ms |

### Load Testing

For load testing, use:
```bash
# Install hey (HTTP load tester)
go install github.com/rakyll/hey@latest

# Run load test
hey -n 1000 -c 10 \
  -H "Authorization: Bearer $TOKEN" \
  "http://localhost:8080/api/v1/feed?userId=1&count=10"
```

---

## 🔍 Analyzing Results

### View Test Results

```bash
# View latest test results
cat test-results/feed_response_*.json | jq '.'

# Count reels
cat test-results/feed_response_*.json | jq '. | length'

# Get reel titles
cat test-results/feed_response_*.json | jq '.[].title'

# Get creators
cat test-results/feed_response_*.json | jq '.[].creatorUsername' | sort | uniq

# Get categories
cat test-results/feed_response_*.json | jq '.[].category' | sort | uniq -c
```

### Verify Personalization

```bash
# Compare feeds for different users
# (requires multiple user accounts)
./test-feed-reels-comprehensive.sh > user1_results.txt
# Login as different user
./test-feed-reels-comprehensive.sh > user2_results.txt
diff user1_results.txt user2_results.txt
```

---

## 📚 Related Documentation

- **FEED_SERVICE_COMPLETE_FLOW_SUMMARY.md** - Feed service architecture
- **FRONTEND_INTEGRATION_GUIDE.md** - Frontend integration
- **API_V1_ONLY_GUIDE.md** - API reference
- **OBSERVABILITY_IMPLEMENTATION.md** - Monitoring and metrics

---

## ✅ Success Criteria

A successful test run should show:
- ✅ All 10 tests passing
- ✅ At least 10 reels fetched
- ✅ Response times <1 second
- ✅ Valid reel structure
- ✅ Proper authentication
- ✅ Error handling working

---

**Created**: December 21, 2025  
**Last Updated**: December 21, 2025  
**Status**: ✅ Ready to Use


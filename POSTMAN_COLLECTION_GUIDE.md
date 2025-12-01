# Postman Collection - Complete API Guide

**Updated**: December 21, 2025  
**Status**: ✅ All Endpoints Updated with Correct Paths

---

## 📦 Postman Collections Available

### 1. **Social Media - Complete API Gateway** (NEW - RECOMMENDED)
**File**: `postman/Social Media - Complete API Gateway.postman_collection.json`

**Features**:
- ✅ All endpoints using `/api/v1/` paths
- ✅ Feed fetching with ML ranking
- ✅ Complete feed service endpoints
- ✅ Auto-saves token and userId
- ✅ Comprehensive test scripts
- ✅ Organized by service

### 2. **Social Media - E2E via API Gateway** (Original)
**File**: `postman/Social Media - E2E via API Gateway.postman_collection.json`

**Backup**: `postman/Social Media - E2E via API Gateway.postman_collection.backup.json`

---

## 🚀 Quick Start

### Step 1: Import Collection

1. Open Postman
2. Click **Import** button
3. Select file: `postman/Social Media - Complete API Gateway.postman_collection.json`
4. Click **Import**

### Step 2: Set Variables (Optional)

The collection has default values, but you can override:

| Variable | Default Value | Description |
|----------|---------------|-------------|
| `gateway_base` | http://localhost:8080 | API Gateway URL |
| `username` | demotest | Demo username |
| `password` | Demo@test1 | Demo password |
| `userId` | 1 | User ID (auto-set after login) |
| `token` | (empty) | JWT token (auto-set after login) |

### Step 3: Run Requests

1. **First**: Run `1️⃣ Authentication → Login (Get Token)`
   - This saves the JWT token automatically
   - Also saves userId

2. **Then**: Run any other request
   - Token is automatically added to Authorization header
   - No manual token copying needed!

---

## 📋 API Endpoints Reference

### 🔐 1. Authentication (`/api/v1/auth/*`)

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/v1/auth/login` | POST | Login and get JWT token |
| `/api/v1/auth/register` | POST | Register new user |
| `/api/v1/auth/me` | GET | Get current user info |

**Login Request Body**:
```json
{
  "identifier": "demotest",
  "password": "Demo@test1"
}
```

**Login Response**:
```json
{
  "token": "eyJhbGciOiJIUzUxMiJ9...",
  "userId": 1
}
```

---

### 🎬 2. Feed Service (`/api/v1/feed/*`)

| Endpoint | Method | Query Params | Description |
|----------|--------|--------------|-------------|
| `/api/v1/feed` | GET | `userId`, `count` | **Personalized feed with ML ranking** |
| `/api/v1/feed/category/{category}` | GET | `page`, `size` | Feed by category |
| `/api/v1/feed/trending` | GET | `page`, `size` | Trending reels |
| `/api/v1/feed/search` | GET | `query`, `page`, `size` | Search reels |
| `/api/v1/feed/following` | GET | `userId`, `page`, `size` | Following feed |
| `/api/v1/feed/{reelId}` | GET | - | Single reel details |

**Example: Get Personalized Feed**
```
GET /api/v1/feed?userId=1&count=20
Authorization: Bearer {token}
```

**Response**:
```json
[
  {
    "id": "6",
    "title": "Travel Education Food #761",
    "description": "Auto-generated Education content...",
    "creatorId": "1",
    "creatorUsername": "demotest",
    "category": "Education",
    "score": 109.96,
    "videoUrl": "http://minio:9000/media-files/media/6/...",
    "thumbnailUrl": "http://minio:9000/media-files/thumbs/6/...",
    "viewCount": 0,
    "likeCount": 0,
    "commentCount": 0,
    "shareCount": 0
  }
]
```

**Available Categories**:
- Music
- Gaming
- Education
- Sports
- Comedy
- News
- Food
- Travel
- Fitness
- Fashion
- Art
- Business
- Lifestyle
- Entertainment
- Tech

---

### 🎥 3. Media Service (`/api/v1/media/*`)

| Endpoint | Method | Query Params | Description |
|----------|--------|--------------|-------------|
| `/api/v1/media/reels` | GET | `page`, `size` | All reels (paginated) |
| `/api/v1/media/reels/{id}` | GET | - | Reel by ID |
| `/api/v1/media/reels/creator/{userId}` | GET | `page`, `size` | Reels by creator |
| `/api/v1/media/reels/category/{category}` | GET | `page`, `size` | Reels by category |

---

### 👤 4. User Service (`/api/v1/users/*`, `/api/v1/profiles/*`)

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/v1/profiles/me` | GET | Get my profile |
| `/api/v1/profiles/username/{username}` | GET | Get profile by username |
| `/api/v1/users/{userId}/settings` | GET | Get user settings |
| `/api/v1/users/{userId}/settings` | PUT | Update user settings |

---

### 💬 5. Messaging Service (`/api/v1/conversations/*`)

| Endpoint | Method | Description |
|----------|--------|-------------|
| `/api/v1/conversations` | GET | Get all conversations |
| `/api/v1/conversations` | POST | Create conversation |
| `/api/v1/conversations/{id}/messages` | POST | Send message |

---

## 🧪 Testing Feed Fetching

### Test 1: Personalized Feed (Main Test)

**Request**:
```
GET {{api_base}}/feed?userId={{userId}}&count=20
Authorization: Bearer {{token}}
```

**Expected**:
- Status: 200 OK
- Response: Array of 20 reels
- Each reel has `score` field (ML ranking)
- Categories are diverse
- Response time < 3 seconds

**Postman Test Scripts** (Already included):
```javascript
pm.test('Feed fetched successfully', () => {
    pm.response.to.have.status(200);
});

const jsonData = pm.response.json();

pm.test('Response is array', () => {
    pm.expect(jsonData).to.be.an('array');
});

if (jsonData.length > 0) {
    pm.test('Reels have required fields', () => {
        pm.expect(jsonData[0]).to.have.property('id');
        pm.expect(jsonData[0]).to.have.property('score');
    });
}
```

### Test 2: Category Feed

**Request**:
```
GET {{api_base}}/feed/category/Music?page=0&size=10
Authorization: Bearer {{token}}
```

**Expected**:
- All reels have category = "Music"
- Paginated response

### Test 3: Trending Feed

**Request**:
```
GET {{api_base}}/feed/trending?page=0&size=10
Authorization: Bearer {{token}}
```

**Expected**:
- Reels sorted by trending score
- Mix of recent and popular content

### Test 4: Search

**Request**:
```
GET {{api_base}}/feed/search?query=music&page=0&size=10
Authorization: Bearer {{token}}
```

**Expected**:
- Reels matching "music" in title/description/hashtags

---

## 🔑 Authentication Flow

### Manual Token Setup (if needed)

1. **Run Login Request**
2. **Copy token from response**
3. **Set collection variable**:
   - Click on collection → Variables tab
   - Set `token` to copied value
   - Save

### Automatic Token Setup (Recommended)

The collection has **test scripts** that automatically:
1. Extract token from login response
2. Save to `{{token}}` variable
3. Save userId to `{{userId}}` variable

**You don't need to do anything!** Just run the Login request.

---

## 📊 Collection Organization

```
Social Media - Complete API Gateway
├── 0️⃣ Health Checks
│   └── API Gateway Health
├── 1️⃣ Authentication
│   ├── Login (Get Token) ⭐
│   ├── Get Current User (Me)
│   └── Register New User
├── 2️⃣ Feed Service ⭐⭐⭐
│   ├── Get Personalized Feed
│   ├── Get Feed by Category
│   ├── Get Trending Reels
│   ├── Search Reels
│   ├── Get Following Feed
│   └── Get Single Reel
├── 3️⃣ Media Service
│   ├── Get All Reels (Paginated)
│   ├── Get Reel by ID
│   ├── Get Reels by Creator
│   └── Get Reels by Category
├── 4️⃣ User Service
│   ├── Get My Profile
│   ├── Get Profile by Username
│   ├── Get User Settings
│   └── Update User Settings
└── 5️⃣ Messaging Service
    ├── Get Conversations
    ├── Create Conversation
    └── Send Message
```

⭐ = Must run first  
⭐⭐⭐ = Main feature

---

## 🎯 Common Use Cases

### Use Case 1: Fetch and Display Feed

**Steps**:
1. Run: `1️⃣ Authentication → Login`
2. Run: `2️⃣ Feed Service → Get Personalized Feed`
3. Inspect response for reels array
4. Each reel has video URL, thumbnail, title, category, score

### Use Case 2: Browse by Category

**Steps**:
1. Login (if not already)
2. Run: `2️⃣ Feed Service → Get Feed by Category`
3. Change category in URL (Music, Gaming, etc.)
4. Get filtered results

### Use Case 3: Search Content

**Steps**:
1. Login
2. Run: `2️⃣ Feed Service → Search Reels`
3. Modify `query` parameter
4. Get search results

---

## 🐛 Troubleshooting

### Issue 1: "Unauthorized" (401)

**Problem**: Token not set or expired

**Solution**:
1. Run `1️⃣ Authentication → Login` again
2. Check {{token}} variable is set
3. Verify Authorization header includes token

### Issue 2: "Not Found" (404)

**Problem**: Wrong endpoint path

**Solution**:
- Verify using `/api/v1/` prefix
- Check endpoint spelling
- Ensure service is running

### Issue 3: Empty Feed

**Problem**: No reels in database

**Solution**:
```bash
# Generate test reels
cd content-generator-testing
./mvnw spring-boot:run
```

### Issue 4: No ML Scores

**Problem**: ML model not running

**Solution**:
```bash
# Check ML model
podman logs ml-model

# Restart if needed
podman restart ml-model
```

---

## 📦 Variables Reference

### Collection Variables

| Variable | Type | Auto-Set | Description |
|----------|------|----------|-------------|
| `gateway_base` | String | No | API Gateway base URL |
| `api_base` | String | No | Computed: {{gateway_base}}/api/v1 |
| `username` | String | No | Login username |
| `password` | String | No | Login password |
| `token` | String | **Yes** | JWT token (set after login) |
| `userId` | String | **Yes** | User ID (set after login) |
| `reelId` | String | **Yes** | Reel ID (set after fetching feed) |
| `conversationId` | String | **Yes** | Conversation ID (set after creating) |

### Environment Variables (Optional)

You can create environments for different stages:

**Development** (localhost):
```json
{
  "gateway_base": "http://localhost:8080"
}
```

**Production**:
```json
{
  "gateway_base": "https://your-domain.com"
}
```

---

## 🔥 Advanced Features

### 1. Pre-request Scripts

Already included for automatic authentication

### 2. Test Scripts

Each request has test scripts to:
- Validate response status
- Check required fields
- Extract and save variables
- Log results to console

### 3. Request Descriptions

Hover over request name to see:
- What the endpoint does
- Query parameters
- Expected response

---

## 📝 Example Workflow

### Complete Feed Testing Workflow

```
1. Health Check
   → GET /actuator/health
   → Verify: 200 OK

2. Login
   → POST /api/v1/auth/login
   → Save: token, userId

3. Get Personalized Feed
   → GET /api/v1/feed?userId=1&count=20
   → Verify: 20 reels, all have scores
   → Save: first reelId

4. Get Feed by Category
   → GET /api/v1/feed/category/Music
   → Verify: All Music category

5. Get Trending
   → GET /api/v1/feed/trending
   → Verify: Sorted by popularity

6. Search
   → GET /api/v1/feed/search?query=test
   → Verify: Matching results

7. Get Single Reel
   → GET /api/v1/feed/{{reelId}}
   → Verify: Reel details
```

---

## 📚 Documentation Links

- **API Gateway**: `api-gateway/README.md`
- **Feed Service**: `FEED_REELS_TESTING_GUIDE.md`
- **Feed Analysis**: `FEED_ANALYSIS_REPORT.md`
- **Frontend Guide**: `FRONTEND_QUICK_START.md`

---

## ✅ Checklist

Before using the collection:

- [ ] API Gateway running (port 8080)
- [ ] Feed Service running (port 8083)
- [ ] ML Model running (port 5000)
- [ ] Database services running
- [ ] Collection imported into Postman
- [ ] Variables configured (if customizing)
- [ ] Demo user exists (demotest/Demo@test1)
- [ ] Test reels available in database

After importing:

- [ ] Run Health Check
- [ ] Run Login
- [ ] Verify token saved
- [ ] Run Get Personalized Feed
- [ ] Verify reels have ML scores
- [ ] Test other endpoints

---

## 🎉 Summary

**What You Have**:
- ✅ Complete Postman collection with all endpoints
- ✅ Correct `/api/v1/` paths
- ✅ Feed fetching with ML ranking
- ✅ Automatic token management
- ✅ Test scripts for validation
- ✅ Organized by service
- ✅ Ready to use!

**Files**:
- `Social Media - Complete API Gateway.postman_collection.json` (NEW)
- `Social Media - E2E via API Gateway.postman_collection.json` (Original)
- `Social Media - E2E via API Gateway.postman_collection.backup.json` (Backup)

**Import and start testing!** 🚀

---

**Created**: December 21, 2025  
**Status**: ✅ Ready to Use  
**Last Updated**: December 21, 2025, 5:00 PM IST


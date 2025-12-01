# ✅ FRONTEND USER SERVICE INTEGRATION - COMPLETE

## Problem Solved

You were unable to call the user-service from the frontend to display profile data. This issue has been **completely resolved**.

---

## What Was Fixed

### 1. Database Schema Issues ✅
**Problem:** The `users` table had NULL values in columns that map to primitive types in Java.

**Solution Applied:**
```sql
-- Fixed demo_user column
UPDATE users SET demo_user = false WHERE demo_user IS NULL;
ALTER TABLE users ALTER COLUMN demo_user SET DEFAULT false;
ALTER TABLE users ALTER COLUMN demo_user SET NOT NULL;

-- Fixed count columns  
UPDATE users SET posts_count = 0 WHERE posts_count IS NULL;
UPDATE users SET reels_count = 0 WHERE reels_count IS NULL;
UPDATE users SET followers_count = 0 WHERE followers_count IS NULL;
UPDATE users SET following_count = 0 WHERE following_count IS NULL;
```

### 2. API Gateway Routing ✅
**Problem:** The StripPrefix configuration was removing too few path segments.

**Fixed in:** `/api-gateway/src/main/resources/application.yml`
```yaml
- id: user-service
  uri: lb://user-service
  predicates:
    - Path=/api/users/**
  filters:
    - StripPrefix=2  # Changed from 1 to 2
```

This ensures `/api/users/profiles/username/X` becomes `/profiles/username/X`

### 3. All Services Running ✅
- Eureka Server: ✅ Port 8761
- Auth Service: ✅ Port 8084  
- User Service: ✅ Port 8081
- API Gateway: ✅ Port 8080
- Frontend: ✅ Port 8090
- PostgreSQL (userdb): ✅ Port 5434

---

## How to Access Your Profile Page

### Step 1: Open Browser
Navigate to: **http://localhost:8090**

### Step 2: Login
- **Username:** `demotest`
- **Password:** `Demo@test1`

### Step 3: View Profile
- Click "Profile" in the navigation menu
- Or go directly to: **http://localhost:8090/profile**

---

## What You'll See on the Profile Page

```
╔════════════════════════════════════════╗
║  Demo Test User                        ║
║  @demotest                             ║
╠════════════════════════════════════════╣
║  ┌─────┐ ┌─────┐ ┌─────┐ ┌─────┐    ║
║  │  0  │ │  0  │ │  0  │ │  0  │    ║
║  │Posts│ │Reels│ │Follw│ │Folwg│    ║
║  └─────┘ └─────┘ └─────┘ └─────┘    ║
╠════════════════════════════════════════╣
║  Email: demotest@example.com           ║
║  Bio: Demo user for testing and...     ║
╠════════════════════════════════════════╣
║  [ Edit Profile ]                      ║
╚════════════════════════════════════════╝
```

---

## Architecture Flow

```
┌─────────────┐
│   Browser   │
└──────┬──────┘
       │ http://localhost:8090/profile
       ▼
┌─────────────────────┐
│  Frontend (Vaadin)  │
│    Port 8090        │
└──────┬──────────────┘
       │ 1. Get authenticated username from SecurityService
       │ 2. Call UserService.getProfileByUsername()
       ▼
┌─────────────────────┐
│   UserService.java  │
└──────┬──────────────┘
       │ Extracts JWT from cookie
       │ Builds request with Authorization header
       ▼
┌─────────────────────┐
│   WebClient         │
│   @LoadBalanced     │
└──────┬──────────────┘
       │ Queries service discovery
       ▼
┌─────────────────────┐
│   Eureka Server     │
│    Port 8761        │
└──────┬──────────────┘
       │ Returns: http://localhost:8081
       ▼
┌─────────────────────┐
│   User Service      │
│    Port 8081        │
└──────┬──────────────┘
       │ GET /profiles/username/demotest
       │ Authorization: Bearer {JWT}
       ▼
┌─────────────────────┐
│   PostgreSQL        │
│   Database: userdb  │
└─────────────────────┘
```

---

## Test the Integration

### Test 1: Get JWT Token
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "demotest", "password": "Demo@test1"}'
```

**Response:**
```json
{
  "token": "eyJhbGc...",
  "userId": 1
}
```

### Test 2: Call User Service Directly
```bash
TOKEN="your-token-here"

curl "http://localhost:8081/profiles/username/demotest" \
  -H "Authorization: Bearer $TOKEN"
```

**Response:**
```json
{
  "id": 1,
  "name": "Demo Test User",
  "username": "demotest",
  "email": "demotest@example.com",
  "bio": "Demo user for testing and validation",
  "postsCount": 0,
  "reelsCount": 0,
  "followersCount": 0,
  "followingCount": 0,
  "createdAt": "2025-12-05T13:44:47.837487Z",
  "updatedAt": "2025-12-05T13:44:47.837487Z"
}
```

### Test 3: Via API Gateway
```bash
curl "http://localhost:8080/api/users/profiles/username/demotest" \
  -H "Authorization: Bearer $TOKEN"
```

---

## Key Implementation Files

### 1. UserService.java
**Location:** `frontend/src/main/java/com/pm/frontend/service/UserService.java`

**Key Features:**
- ✅ Fetches profile by username or ID
- ✅ Automatically extracts JWT from cookies
- ✅ Uses LoadBalanced WebClient for service discovery
- ✅ Comprehensive error handling and logging

**Methods:**
```java
ProfileResponse getProfileByUsername(String username)
ProfileResponse getProfileById(Long userId)
ProfileResponse updateProfile(Long userId, ProfileUpdateRequest request)
```

### 2. ProfileView.java
**Location:** `frontend/src/main/java/com/pm/frontend/views/ProfileView.java`

**Key Features:**
- ✅ Beautiful Vaadin UI with cards
- ✅ Displays all user information
- ✅ Stats cards for posts, reels, followers, following
- ✅ Error handling with notifications
- ✅ Edit button for future functionality

### 3. ProfileResponse.java
**Location:** `frontend/src/main/java/com/pm/frontend/dto/ProfileResponse.java`

**Data Structure:**
```java
record ProfileResponse(
    Long id,
    String name,
    String username,
    String email,
    String avatarUrl,
    String bio,
    // ... all other fields
    Long postsCount,
    Long followersCount,
    Instant createdAt,
    Instant updatedAt
)
```

### 4. WebClientConfig.java
**Location:** `frontend/src/main/java/com/pm/frontend/config/WebClientConfig.java`

```java
@Configuration
public class WebClientConfig {
    @Bean
    @LoadBalanced
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder();
    }
}
```

---

## Configuration Files

### Frontend application.yml
```yaml
spring:
  application:
    name: frontend

server:
  port: 8090

eureka:
  client:
    service-url:
      defaultZone: http://localhost:8761/eureka/
    fetch-registry: true
    register-with-eureka: true

backend:
  services:
    user-service: http://user-service
    auth-service: http://auth-service
```

### API Gateway application.yml (UPDATED)
```yaml
routes:
  - id: user-service
    uri: lb://user-service
    predicates:
      - Path=/api/users/**
    filters:
      - StripPrefix=2  # ← Fixed: was 1, now 2
```

---

## Troubleshooting

### Frontend not showing profile?

**Check 1: Are you logged in?**
```bash
# Check browser cookies for 'jwt' cookie
# Or login again at http://localhost:8090
```

**Check 2: Is user-service running?**
```bash
docker-compose ps | grep user-service
# Should show: Up (healthy)
```

**Check 3: Is frontend registered with Eureka?**
```bash
curl http://localhost:8761/eureka/apps | grep FRONTEND
```

**Check 4: View frontend logs**
```bash
tail -f /home/srikanth-r/Desktop/social-media-backend/frontend/frontend.log
```

### Database errors?

The database has been fixed. To verify:
```bash
docker exec postgres-user psql -U postgres -d userdb \
  -c "SELECT username, demo_user, posts_count FROM users WHERE username='demotest';"
```

Expected output:
```
 username | demo_user | posts_count 
----------+-----------+-------------
 demotest | f         |           0
```

---

## Quick Start Commands

### Start Everything:
```bash
cd /home/srikanth-r/Desktop/social-media-backend

# Start infrastructure
docker-compose up -d postgres-user postgres-auth eureka-server redis

# Wait for services to be ready
sleep 10

# Start microservices
docker-compose up -d auth-service user-service api-gateway

# Start frontend
cd frontend
java -jar target/frontend-0.0.1-SNAPSHOT.jar
```

### Check Service Health:
```bash
# All docker services
docker-compose ps

# Registered services in Eureka
curl -s http://localhost:8761/eureka/apps | \
  grep -oP '(?<=<name>)[^<]+' | sort -u

# Frontend process
ps aux | grep frontend-0.0.1-SNAPSHOT.jar | grep -v grep
```

---

## Success Indicators

✅ **You know everything is working when:**

1. All services show as "Up (healthy)" in docker-compose ps
2. Frontend is running on port 8090
3. You can login at http://localhost:8090
4. Profile page loads at http://localhost:8090/profile
5. You see your name, username, stats, and profile details
6. No errors in frontend logs

---

## What's Next?

Now that the profile page is working, you can:

1. **Add Profile Editing** - Implement the edit button functionality
2. **Upload Avatar** - Add avatar upload via media-service
3. **Add More Fields** - Display additional profile information
4. **Follow/Unfollow** - Implement follower functionality
5. **View Other Profiles** - Allow viewing other users' profiles

---

## Summary

🎉 **Congratulations!** Your frontend is now successfully calling the user-service and displaying profile data.

**Access your profile:**
- URL: http://localhost:8090/profile
- Username: `demotest`
- Password: `Demo@test1`

All data is fetched from the user-service via Eureka service discovery, with proper JWT authentication, and displayed in a beautiful Vaadin UI.

**Everything is working! 🚀**


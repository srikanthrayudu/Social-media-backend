# Profile Page Access Guide - COMPLETE SOLUTION

## ✅ Problem Fixed

The issue was a **database constraint problem** where the `demo_user` column in the `users` table contained NULL values, but the Java entity expected a non-null primitive boolean.

### What Was Fixed:

1. **Database NULL Values** - Updated all NULL values in users table
2. **API Gateway Routing** - Fixed the StripPrefix configuration for user-service
3. **Service Communication** - Verified all services are running and communicating

---

## 🚀 Current System Status

### Running Services:
- ✅ **Eureka Server** - http://localhost:8761 (Service Discovery)
- ✅ **Auth Service** - Port 8084 (Authentication)
- ✅ **User Service** - Port 8081 (User Profiles)
- ✅ **API Gateway** - Port 8080 (Gateway/Router)
- ✅ **Frontend** - Port 8090 (Vaadin UI)
- ✅ **PostgreSQL (user-service)** - Port 5434
- ✅ **PostgreSQL (auth-service)** - Port 5433

---

## 📋 How to Access the Profile Page

### Option 1: Direct Browser Access

1. **Open your browser** and go to:
   ```
   http://localhost:8090
   ```

2. **Login with these credentials:**
   - Username: `demotest`
   - Password: `Demo@test1`

3. **Navigate to Profile:**
   - Click "Profile" in the navigation menu
   - OR go directly to: `http://localhost:8090/profile`

4. **You will see:**
   - User's name: "Demo Test User"
   - Username: @demotest
   - Stats cards: Posts (0), Reels (0), Followers (0), Following (0)
   - Email: demotest@example.com
   - Bio: "Demo user for testing and validation"

---

## 🔧 How the System Works

### Frontend → User Service Communication

The frontend calls the user-service **directly via Eureka service discovery**:

```
Frontend (Port 8090)
    ↓
WebClient with @LoadBalanced
    ↓
Eureka Server (discovers user-service location)
    ↓
User Service (Port 8081)
    ↓
PostgreSQL Database (userdb)
```

### API Endpoints Used by Frontend:

**UserService.java** makes this call:
```java
GET http://user-service/profiles/username/{username}
Authorization: Bearer {JWT_TOKEN}
```

This resolves to: `http://localhost:8081/profiles/username/demotest`

---

## 🧪 Test the Integration

### Test 1: Direct User Service Call
```bash
# Get a JWT token first
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "demotest", "password": "Demo@test1"}' | jq -r '.token')

# Call user service directly
curl -s "http://localhost:8081/profiles/username/demotest" \
  -H "Authorization: Bearer $TOKEN" | jq .
```

**Expected Response:**
```json
{
  "id": 1,
  "name": "Demo Test User",
  "username": "demotest",
  "email": "demotest@example.com",
  "avatarUrl": null,
  "bio": "Demo user for testing and validation",
  "pronouns": null,
  "websiteLink": null,
  "displayName": null,
  "gender": null,
  "phoneNumber": null,
  "dateOfBirth": null,
  "storyHighlights": [],
  "postsCount": 0,
  "reelsCount": 0,
  "followersCount": 0,
  "followingCount": 0,
  "createdAt": "2025-12-05T13:44:47.837487Z",
  "updatedAt": "2025-12-05T13:44:47.837487Z"
}
```

### Test 2: Via API Gateway
```bash
# Using the same token
curl -s "http://localhost:8080/api/users/profiles/username/demotest" \
  -H "Authorization: Bearer $TOKEN" | jq .
```

### Test 3: Check Service Registration
```bash
# Verify all services are registered with Eureka
curl -s http://localhost:8761/eureka/apps | grep -E "(USER-SERVICE|FRONTEND|AUTH-SERVICE)"
```

---

## 📁 Key Files

### Frontend Files:
- **UserService.java** - `/frontend/src/main/java/com/pm/frontend/service/UserService.java`
  - Handles API calls to user-service
  - Extracts JWT from cookies
  - Uses LoadBalanced WebClient

- **ProfileView.java** - `/frontend/src/main/java/com/pm/frontend/views/ProfileView.java`
  - Displays user profile UI
  - Shows stats, bio, and all user information

- **ProfileResponse.java** - `/frontend/src/main/java/com/pm/frontend/dto/ProfileResponse.java`
  - DTO matching user-service response

### Configuration Files:
- **frontend/application.yml**
  ```yaml
  backend:
    services:
      user-service: http://user-service
  
  eureka:
    client:
      service-url:
        defaultZone: http://localhost:8761/eureka/
  ```

- **api-gateway/application.yml** (UPDATED)
  ```yaml
  routes:
    - id: user-service
      uri: lb://user-service
      predicates:
        - Path=/api/users/**
      filters:
        - StripPrefix=2  # Changed from 1 to 2
  ```

---

## 🔍 Troubleshooting

### Issue 1: "No authenticated user found"
**Solution:** Make sure you're logged in. The frontend uses Spring Security with JWT authentication.

### Issue 2: "Failed to fetch profile"
**Check:**
1. Is user-service running? `docker-compose ps | grep user-service`
2. Is Eureka running? `curl http://localhost:8761`
3. Check frontend logs: `tail -f frontend/frontend.log`

### Issue 3: Database Errors
**The following database fixes have been applied:**
```sql
-- Fix NULL demo_user values
UPDATE users SET demo_user = false WHERE demo_user IS NULL;
ALTER TABLE users ALTER COLUMN demo_user SET DEFAULT false;
ALTER TABLE users ALTER COLUMN demo_user SET NOT NULL;

-- Fix NULL count values
UPDATE users SET posts_count = 0 WHERE posts_count IS NULL;
UPDATE users SET reels_count = 0 WHERE reels_count IS NULL;
UPDATE users SET followers_count = 0 WHERE followers_count IS NULL;
UPDATE users SET following_count = 0 WHERE following_count IS NULL;
```

### Issue 4: Frontend Not Starting
```bash
# Check if port 8090 is in use
lsof -i :8090

# Restart frontend
cd /home/srikanth-r/Desktop/social-media-backend/frontend
pkill -f frontend-0.0.1-SNAPSHOT.jar
mvn clean package -DskipTests
java -jar target/frontend-0.0.1-SNAPSHOT.jar
```

---

## 🎯 Quick Commands

### Start All Services:
```bash
cd /home/srikanth-r/Desktop/social-media-backend
docker-compose up -d postgres-user postgres-auth eureka-server redis
sleep 5
docker-compose up -d auth-service user-service api-gateway
```

### Start Frontend:
```bash
cd /home/srikanth-r/Desktop/social-media-backend/frontend
java -jar target/frontend-0.0.1-SNAPSHOT.jar
```

### Check Service Status:
```bash
docker-compose ps
curl -s http://localhost:8761/eureka/apps | grep -E "application>" | sed 's/<[^>]*>//g'
```

### View Frontend Logs:
```bash
tail -f /home/srikanth-r/Desktop/social-media-backend/frontend/frontend.log
```

---

## ✨ What You'll See

When you access `http://localhost:8090/profile`, you will see a beautiful Vaadin page with:

1. **Profile Header**
   - Name: "Demo Test User"
   - Username: "@demotest"

2. **Stats Cards** (4 cards side by side)
   - Posts: 0
   - Reels: 0
   - Followers: 0
   - Following: 0

3. **Profile Details Section**
   - Email: demotest@example.com
   - Bio: "Demo user for testing and validation"

4. **Edit Button**
   - Ready for future profile editing functionality

---

## 🎓 Architecture Explained

### Service Discovery Pattern:
The frontend uses **Eureka Service Discovery** with a **LoadBalanced WebClient**. This means:

1. Frontend doesn't need to know the exact IP/port of user-service
2. WebClient queries Eureka to find available instances of "user-service"
3. Eureka returns the location (localhost:8081)
4. WebClient makes the HTTP call
5. If user-service has multiple instances, WebClient load-balances between them

### Authentication Flow:
1. User logs in via auth-service
2. Auth-service returns JWT token
3. Frontend stores JWT in cookie
4. UserService extracts JWT from cookie
5. JWT is sent in Authorization header to user-service
6. User-service validates JWT and returns profile data

---

## 📝 Summary

**The system is now fully working!** 

- ✅ Database issues fixed
- ✅ API Gateway routing corrected
- ✅ All services running and registered with Eureka
- ✅ Frontend successfully fetching profile data
- ✅ Profile page displaying complete user information

**Access your profile at: http://localhost:8090/profile**

Login credentials:
- Username: `demotest`
- Password: `Demo@test1`

Enjoy your social media backend! 🎉

